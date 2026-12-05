package kr.ac.kopo.inquiry.service;

import java.util.List;

import kr.ac.kopo.common.dao.AuditDAO;
import kr.ac.kopo.common.dao.AuditDAOImpl;
import kr.ac.kopo.inquiry.dao.InquiryDAO;
import kr.ac.kopo.inquiry.dao.InquiryDAOImpl;
import kr.ac.kopo.inquiry.vo.InquiryVO;
import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.util.TransactionManager;
import kr.ac.kopo.word.dao.WordDAO;
import kr.ac.kopo.word.dao.WordDAOImpl;
import kr.ac.kopo.word.service.WordValidator;
import kr.ac.kopo.word.vo.WordVO;

/**
 * 단어 추가 문의 (INQ-001 ~ 003, ADMIN-009)
 */
public class InquiryServiceImpl implements InquiryService {

	private InquiryDAO inquiryDao;
	private WordDAO wordDao;
	private AuditDAO auditDao;

	public InquiryServiceImpl() {
		inquiryDao = new InquiryDAOImpl();
		wordDao = new WordDAOImpl();
		auditDao = new AuditDAOImpl();
	}

	// ------------------------------------------------------------------
	// 회원
	// ------------------------------------------------------------------

	@Override
	public void register(long memberNo, String word, String pos, String meaning, String reason) {
		String w = TextUtil.normalizeWord(word);
		if (TextUtil.isBlank(w)) {
			throw new ServiceException("추가를 원하는 독일어 단어를 입력해 주세요.");
		}
		if (w.length() > 100) {
			throw new ServiceException("단어는 100자 이하로 입력해 주세요.");
		}
		if (!TextUtil.isValidPosInput(pos)) {
			throw new ServiceException("품사가 올바르지 않습니다.");
		}
		String p = TextUtil.normalizePos(pos);

		InquiryVO v = new InquiryVO();
		v.setMemberNo(memberNo);
		v.setWord(w);
		v.setPos(p);
		v.setMeaning(TextUtil.limit(TextUtil.trimToNull(meaning), 500));
		v.setReason(TextUtil.limit(TextUtil.trimToNull(reason), 1000));

		try {
			TransactionManager.executeVoid(conn -> {
				WordVO exists = wordDao.findByWordAndPos(conn, w, p);
				if (exists != null) {
					throw new ServiceException("이미 등록된 단어입니다 : " + exists.getWord() + " (" + exists.getPos() + ") - 단어 목록에서 검색해 보세요.");
				}
				inquiryDao.insert(conn, v);
			});
		} catch (RuntimeException e) {
			if (JdbcUtil.isUniqueViolation(e)) {
				throw new ServiceException("같은 단어로 접수·처리 중인 문의가 이미 있습니다.");
			}
			throw e;
		}
	}

	@Override
	public List<InquiryVO> getMyList(long memberNo) {
		return TransactionManager.execute(conn -> inquiryDao.findByMember(conn, memberNo));
	}

	@Override
	public InquiryVO getMyInquiry(long memberNo, long inqNo) {
		InquiryVO v = TransactionManager.execute(conn -> inquiryDao.findByNo(conn, inqNo));
		if (v == null || v.getMemberNo() != memberNo) {
			throw new ServiceException("문의를 찾을 수 없습니다.");
		}
		return v;
	}

	@Override
	public void cancel(long memberNo, long inqNo) {
		TransactionManager.executeVoid(conn -> {
			if (inquiryDao.deleteIfReceived(conn, inqNo, memberNo) == 0) {
				throw new ServiceException("'접수' 상태인 본인 문의만 취소할 수 있습니다.");
			}
		});
	}

	// ------------------------------------------------------------------
	// 관리자 (F-33)
	// ------------------------------------------------------------------

	@Override
	public List<InquiryVO> getAll(String status) {
		String s = TextUtil.trimToNull(status);
		return TransactionManager.execute(conn -> inquiryDao.findAll(conn, s));
	}

	@Override
	public InquiryVO getInquiry(long inqNo) {
		InquiryVO v = TransactionManager.execute(conn -> inquiryDao.findByNo(conn, inqNo));
		if (v == null) {
			throw new ServiceException("존재하지 않는 문의입니다.");
		}
		return v;
	}

	@Override
	public void startProcessing(long inqNo, String adminId) {
		TransactionManager.executeVoid(conn -> {
			if (inquiryDao.startProcessing(conn, inqNo, adminId) == 0) {
				throw new ServiceException("'접수' 상태인 문의만 처리를 시작할 수 있습니다. (회원이 취소했거나 이미 처리됨)");
			}
		});
	}

	/**
	 * 완료 : 기존 단어에 연결(existingWordNo > 0) 또는 새 단어 등록(newWord)
	 * 연결 단어의 표기는 문의 단어와 NFC·trim 후 같아야 함 (품사는 달라도 됨)
	 */
	@Override
	public void complete(long inqNo, String adminId, String answer, long existingWordNo, WordVO newWord) {
		try {
			TransactionManager.executeVoid(conn -> {
				InquiryVO v = inquiryDao.findByNo(conn, inqNo);
				if (v == null || !"PROCESSING".equals(v.getStatus())) {
					throw new ServiceException("'처리 중' 상태인 문의만 완료할 수 있습니다.");
				}

				WordVO linked;
				if (existingWordNo > 0) {
					linked = wordDao.findByNo(conn, existingWordNo);
					if (linked == null) {
						throw new ServiceException("연결할 단어가 없습니다.");
					}
				} else {
					String err = WordValidator.validate(newWord);
					if (err != null) {
						throw new ServiceException(err);
					}
					if (wordDao.findByWordAndPos(conn, newWord.getWord(), newWord.getPos()) != null) {
						throw new ServiceException("같은 단어(단어+품사)가 이미 있습니다. 기존 단어 번호로 연결해 주세요.");
					}
					long no = wordDao.insert(conn, newWord);
					newWord.setWordNo(no);
					linked = newWord;
					auditDao.insert(conn, adminId, "WORD_ADD", "word#" + no + " " + newWord.getWord() + " (문의#" + inqNo + ")", "등록");
				}

				if (!TextUtil.normalizeWord(linked.getWord()).equals(TextUtil.normalizeWord(v.getWord()))) {
					throw new ServiceException("연결할 단어의 표기가 문의한 단어(" + v.getWord() + ")와 다릅니다.");
				}
				String ans = TextUtil.trimToNull(answer);
				if (ans == null) {
					ans = "요청하신 단어를 등록했습니다.";
				}
				if (inquiryDao.finish(conn, inqNo, "DONE", TextUtil.limit(ans, 1000), adminId, linked.getWordNo()) == 0) {
					throw new ServiceException("문의 상태가 이미 바뀌었습니다.");
				}
				auditDao.insert(conn, adminId, "WORD_INQUIRY_DONE", "inquiry#" + inqNo + " -> word#" + linked.getWordNo(), "완료");
			});
		} catch (RuntimeException e) {
			if (JdbcUtil.isUniqueViolation(e)) {
				throw new ServiceException("같은 단어(단어+품사)가 이미 있습니다.");
			}
			throw e;
		}
	}

	@Override
	public void reject(long inqNo, String adminId, String reason) {
		String r = TextUtil.trimToNull(reason);
		if (r == null) {
			throw new ServiceException("반려 사유를 입력해 주세요.");
		}
		TransactionManager.executeVoid(conn -> {
			if (inquiryDao.finish(conn, inqNo, "REJECTED", TextUtil.limit(r, 1000), adminId, null) == 0) {
				throw new ServiceException("'처리 중' 상태인 문의만 반려할 수 있습니다.");
			}
			auditDao.insert(conn, adminId, "WORD_INQUIRY_REJECT", "inquiry#" + inqNo, "반려");
		});
	}
}
