package kr.ac.kopo.test.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import kr.ac.kopo.test.dao.TestDAO;
import kr.ac.kopo.test.dao.TestDAOImpl;
import kr.ac.kopo.test.dao.WrongWordDAO;
import kr.ac.kopo.test.dao.WrongWordDAOImpl;
import kr.ac.kopo.test.vo.QuestionVO;
import kr.ac.kopo.test.vo.TestVO;
import kr.ac.kopo.test.vo.WrongWordVO;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TransactionManager;
import kr.ac.kopo.word.dao.WordDAO;
import kr.ac.kopo.word.dao.WordDAOImpl;
import kr.ac.kopo.word.vo.WordVO;
import kr.ac.kopo.wordbook.dao.WordbookDAO;
import kr.ac.kopo.wordbook.dao.WordbookDAOImpl;
import kr.ac.kopo.wordbook.vo.WordbookVO;

/**
 * 단어시험 (TEST-001 ~ TEST-005)
 *
 * 잠금 순서는 항상  단어집 행 -> 시험 행  (시작·제출·단어집 삭제·단어 빼기가 서로 기다리며 교착되지 않도록)
 */
public class TestServiceImpl implements TestService {

	public static final String NORMAL = "NORMAL";
	public static final String WRONG = "WRONG";
	public static final int DEFAULT_COUNT = 10;

	private TestDAO testDao;
	private WrongWordDAO wrongDao;
	private WordDAO wordDao;
	private WordbookDAO wordbookDao;

	public TestServiceImpl() {
		testDao = new TestDAOImpl();
		wrongDao = new WrongWordDAOImpl();
		wordDao = new WordDAOImpl();
		wordbookDao = new WordbookDAOImpl();
	}

	/** 시작 화면 : 출제 가능한 문항 수 */
	@Override
	public int countAvailable(long memberNo, long bookNo, String type) {
		return TransactionManager.execute(conn -> {
			WordbookVO book = wordbookDao.findByNo(conn, bookNo);
			checkOwner(book, memberNo);
			return QuestionGenerator.countAvailable(candidates(conn, bookNo, type), wordDao.findAll(conn));
		});
	}

	/**
	 * F-17 / F-21 시험 시작
	 * @param requested      회원이 고른 문항 수
	 * @param confirmedCount 줄어든 문항 수를 회원이 확인한 경우 그 수 (없으면 0)
	 */
	@Override
	public StartResult start(long memberNo, long bookNo, String type, int requested, int confirmedCount) {
		if (requested < 1) {
			throw new ServiceException("문항 수는 1 이상의 정수로 입력해 주세요.");
		}
		String testType = WRONG.equals(type) ? WRONG : NORMAL;
		int limit = confirmedCount > 0 ? Math.min(confirmedCount, requested) : requested;

		return TransactionManager.execute(conn -> {
			WordbookVO locked = wordbookDao.lock(conn, bookNo);
			if (locked == null || locked.getMemberNo() != memberNo) {
				throw new ServiceException("단어집을 찾을 수 없습니다.");
			}
			List<WordVO> cands = candidates(conn, bookNo, testType);
			if (cands.isEmpty()) {
				throw new ServiceException(WRONG.equals(testType) ? "오답 목록이 비어 있습니다." : "빈 단어집은 시험을 볼 수 없습니다.");
			}
			List<QuestionVO> questions = QuestionGenerator.generate(cands, wordDao.findAll(conn), limit);
			if (questions.isEmpty()) {
				throw new ServiceException("보기를 만들 수 있는 단어가 없어 출제할 수 있는 문항이 없습니다.");
			}
			if (questions.size() < limit) {
				// 안내와 확인 사이에 더 줄어든 경우에도 다시 확인
				return StartResult.needConfirm(questions.size());
			}

			// 이전 진행 중 시도는 '종료(교체)' (2시간이 지났으면 '만료')
			testDao.endInProgressOfBook(conn, bookNo, "REPLACED");

			TestVO t = new TestVO();
			t.setMemberNo(memberNo);
			t.setBookNo(bookNo);
			t.setBookName(locked.getName());
			t.setTestType(testType);
			t.setQuestionCount(questions.size());
			long testNo = testDao.insertTest(conn, t);
			for (QuestionVO q : questions) {
				q.setTestNo(testNo);
				testDao.insertQuestion(conn, q);
			}
			return StartResult.started(testNo);
		});
	}

	/** 풀이 화면용 시험 : 만료됐으면 '종료(만료)' 로 바꾼 뒤 돌려줌 */
	@Override
	public TestVO getMyTest(long memberNo, long testNo) {
		return TransactionManager.execute(conn -> {
			TestVO t = testDao.findByNo(conn, testNo);
			if (t == null || t.getMemberNo() != memberNo) {
				throw new ServiceException("시험을 찾을 수 없습니다.");
			}
			if ("IN_PROGRESS".equals(t.getStatus()) && t.isOverdue()) {
				testDao.expireIfOverdue(conn, testNo);
				t = testDao.findByNo(conn, testNo);
			}
			return t;
		});
	}

	/** 풀이용 문항 : 정답 정보를 지운 채로 돌려줌 (제출 전 정답 비공개) */
	@Override
	public List<QuestionVO> getQuestionsForSolve(long memberNo, long testNo) {
		TestVO t = getMyTest(memberNo, testNo);
		if (!"IN_PROGRESS".equals(t.getStatus())) {
			throw new ServiceException("이미 제출되었거나 종료(" + t.getEndReasonName() + ")된 시험입니다.");
		}
		List<QuestionVO> list = TransactionManager.execute(conn -> testDao.findQuestions(conn, testNo));
		for (QuestionVO q : list) {
			q.setAnswerIdx(0);
			q.setCorrect(null);
		}
		return list;
	}

	/** 풀이 중 선택값 임시 저장 */
	@Override
	public boolean saveAnswer(long memberNo, long testNo, int questionNo, int selectedIdx) {
		if (selectedIdx < 1 || selectedIdx > 4) {
			return false;
		}
		return TransactionManager.execute(conn -> {
			TestVO t = testDao.findByNo(conn, testNo);
			if (t == null || t.getMemberNo() != memberNo) {
				return false;
			}
			return testDao.saveSelection(conn, testNo, questionNo, selectedIdx) == 1;
		});
	}

	/**
	 * F-19 제출·채점
	 * 검증 순서 : 소유자 -> 이미 제출이면 기존 결과 -> 진행 중이면 문항별 답안 검증 -> 채점
	 * @param answers  문항 번호 -> 선택한 보기 번호 (같은 문항에 값이 둘 이상이면 컨트롤러에서 거절)
	 */
	@Override
	public long submit(long memberNo, long testNo, Map<Integer, Integer> answers) {
		TestVO first = TransactionManager.execute(conn -> testDao.findByNo(conn, testNo));
		if (first == null || first.getMemberNo() != memberNo) {
			throw new ServiceException("시험을 찾을 수 없습니다.");
		}
		if ("SUBMITTED".equals(first.getStatus())) {
			return testNo;
		}

		return TransactionManager.execute(conn -> {
			// 잠금 순서 : 단어집 -> 시험
			Long bookNo = first.getBookNo();
			boolean bookAlive = bookNo != null && wordbookDao.lock(conn, bookNo) != null;

			TestVO t = testDao.lockByNo(conn, testNo);
			if ("SUBMITTED".equals(t.getStatus())) {
				return testNo;                                   // 동시에 들어온 다른 제출이 먼저 채점함
			}
			if ("ENDED".equals(t.getStatus())) {
				throw new ServiceException("종료(" + t.getEndReasonName() + ")된 시험은 제출할 수 없습니다.");
			}
			if (t.isOverdue()) {
				throw new ServiceException("시험 시간(2시간)이 지나 제출할 수 없습니다.");
			}

			List<QuestionVO> questions = testDao.findQuestions(conn, testNo);
			if (answers.size() != questions.size()) {
				throw new ServiceException("모든 문항에 답해야 제출할 수 있습니다.");
			}
			for (QuestionVO q : questions) {
				Integer sel = answers.get(q.getQuestionNo());
				if (sel == null || sel < 1 || sel > 4) {
					throw new ServiceException(q.getQuestionNo() + "번 문항의 답이 올바르지 않습니다.");
				}
			}

			int correctCnt = 0;
			for (QuestionVO q : questions) {
				int sel = answers.get(q.getQuestionNo());
				boolean ok = sel == q.getAnswerIdx();
				if (ok) {
					correctCnt++;
				}
				testDao.gradeQuestion(conn, testNo, q.getQuestionNo(), sel, ok);
				if (bookAlive) {
					applyWrongList(conn, bookNo, q.getWordNo(), ok);
				}
			}
			if (testDao.markSubmitted(conn, testNo, correctCnt) == 0) {
				throw new ServiceException("시험 상태가 바뀌어 제출하지 못했습니다.");
			}
			return testNo;
		});
	}

	/** 오답 목록 반영 : 지금 단어집에 담겨 있는 단어만 (MERGE 의 USING 절이 단어집 항목 기준) */
	private void applyWrongList(Connection conn, long bookNo, long wordNo, boolean correct) throws SQLException {
		if (correct) {
			wrongDao.resolve(conn, bookNo, wordNo);
		} else {
			wrongDao.recordWrong(conn, bookNo, wordNo);
		}
	}

	/** 채점 결과 (제출 완료된 본인 시험만) */
	@Override
	public List<QuestionVO> getResultQuestions(long memberNo, long testNo) {
		TestVO t = getMyTest(memberNo, testNo);
		if (!"SUBMITTED".equals(t.getStatus())) {
			throw new ServiceException("제출하지 않은 시험입니다.");
		}
		return TransactionManager.execute(conn -> testDao.findQuestions(conn, testNo));
	}

	@Override
	public List<TestVO> getHistory(long memberNo) {
		return TransactionManager.execute(conn -> testDao.findSubmittedByMember(conn, memberNo));
	}

	@Override
	public List<WrongWordVO> getWrongWords(long memberNo, long bookNo) {
		return TransactionManager.execute(conn -> {
			checkOwner(wordbookDao.findByNo(conn, bookNo), memberNo);
			return wrongDao.findByBook(conn, bookNo);
		});
	}

	private List<WordVO> candidates(Connection conn, long bookNo, String type) throws SQLException {
		return WRONG.equals(type) ? wrongDao.findWrongWords(conn, bookNo) : wordbookDao.findWords(conn, bookNo);
	}

	private void checkOwner(WordbookVO book, long memberNo) {
		if (book == null || book.getMemberNo() != memberNo) {
			throw new ServiceException("단어집을 찾을 수 없습니다.");
		}
	}
}
