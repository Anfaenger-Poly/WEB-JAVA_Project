package kr.ac.kopo.test.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import kr.ac.kopo.test.vo.QuestionVO;
import kr.ac.kopo.test.vo.TestVO;
import kr.ac.kopo.util.JdbcUtil;

public class TestDAOImpl implements TestDAO {

	/** 시험 시도 유효 시간 (TEST-001) */
	private static final String OVERDUE = "start_at <= SYSTIMESTAMP - INTERVAL '2' HOUR";

	private static final String COLUMNS =
			"test_no, member_no, book_no, book_name, test_type, status, end_reason, q_count, correct_cnt, "
			+ "TO_CHAR(start_at, 'YYYY-MM-DD HH24:MI') AS start_at, TO_CHAR(submit_at, 'YYYY-MM-DD HH24:MI') AS submit_at, "
			+ "CASE WHEN " + OVERDUE + " THEN 1 ELSE 0 END AS overdue ";

	private TestVO map(ResultSet rs) throws SQLException {
		TestVO t = new TestVO();
		t.setTestNo(rs.getLong("test_no"));
		t.setMemberNo(rs.getLong("member_no"));
		long bookNo = rs.getLong("book_no");
		t.setBookNo(rs.wasNull() ? null : bookNo);
		t.setBookName(rs.getString("book_name"));
		t.setTestType(rs.getString("test_type"));
		t.setStatus(rs.getString("status"));
		t.setEndReason(rs.getString("end_reason"));
		t.setQuestionCount(rs.getInt("q_count"));
		int c = rs.getInt("correct_cnt");
		t.setCorrectCnt(rs.wasNull() ? null : c);
		t.setStartAt(rs.getString("start_at"));
		t.setSubmitAt(rs.getString("submit_at"));
		t.setOverdue(rs.getInt("overdue") == 1);
		return t;
	}

	private QuestionVO mapQuestion(ResultSet rs) throws SQLException {
		QuestionVO q = new QuestionVO();
		q.setTestNo(rs.getLong("test_no"));
		q.setQuestionNo(rs.getInt("q_no"));
		q.setWordNo(rs.getLong("word_no"));
		q.setDirection(rs.getString("direction"));
		q.setQuestion(rs.getString("question"));
		List<String> choices = new ArrayList<>();
		for (int i = 1; i <= 4; i++) {
			choices.add(rs.getString("choice" + i));
		}
		q.setChoices(choices);
		q.setAnswerIdx(rs.getInt("answer_idx"));
		int sel = rs.getInt("selected_idx");
		q.setSelectedIdx(rs.wasNull() ? null : sel);
		q.setCorrect(rs.getString("is_correct"));
		return q;
	}

	@Override
	public long insertTest(Connection conn, TestVO t) throws SQLException {
		long no = JdbcUtil.nextVal(conn, "seq_test_no");
		String sql  = "INSERT INTO test(test_no, member_no, book_no, book_name, test_type, q_count) ";
		       sql += "VALUES (?, ?, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, no, t.getMemberNo(), t.getBookNo(), t.getBookName(), t.getTestType(), t.getQuestionCount());
		return no;
	}

	@Override
	public void insertQuestion(Connection conn, QuestionVO q) throws SQLException {
		String sql  = "INSERT INTO test_question(test_no, q_no, word_no, direction, question, choice1, choice2, choice3, choice4, answer_idx) ";
		       sql += "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ";
		List<String> c = q.getChoices();
		JdbcUtil.update(conn, sql, q.getTestNo(), q.getQuestionNo(), q.getWordNo(), q.getDirection(), q.getQuestion(),
				c.get(0), c.get(1), c.get(2), c.get(3), q.getAnswerIdx());
	}

	@Override
	public TestVO findByNo(Connection conn, long testNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM test WHERE test_no = ?", this::map, testNo);
	}

	@Override
	public TestVO lockByNo(Connection conn, long testNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM test WHERE test_no = ? FOR UPDATE", this::map, testNo);
	}

	@Override
	public List<QuestionVO> findQuestions(Connection conn, long testNo) throws SQLException {
		String sql = "SELECT * FROM test_question WHERE test_no = ? ORDER BY q_no";
		return JdbcUtil.queryList(conn, sql, this::mapQuestion, testNo);
	}

	/** 제출 완료된 내 시험 기록 (최신순) */
	@Override
	public List<TestVO> findSubmittedByMember(Connection conn, long memberNo) throws SQLException {
		String sql  = "SELECT " + COLUMNS + " FROM test WHERE member_no = ? AND status = 'SUBMITTED' ";
		       sql += " ORDER BY submit_at DESC, test_no DESC ";
		return JdbcUtil.queryList(conn, sql, this::map, memberNo);
	}

	/**
	 * 단어집의 진행 중 시도 종료 (교체 / 단어집 삭제)
	 * 만료 시각이 지났으면 사유는 항상 '만료' (서버 시각으로 만료를 먼저 판정)
	 */
	@Override
	public int endInProgressOfBook(Connection conn, long bookNo, String reason) throws SQLException {
		String sql  = "UPDATE test SET status = 'ENDED', end_reason = CASE WHEN " + OVERDUE + " THEN 'EXPIRED' ELSE ? END ";
		       sql += " WHERE book_no = ? AND status = 'IN_PROGRESS' ";
		return JdbcUtil.update(conn, sql, reason, bookNo);
	}

	@Override
	public int expireIfOverdue(Connection conn, long testNo) throws SQLException {
		String sql = "UPDATE test SET status = 'ENDED', end_reason = 'EXPIRED' WHERE test_no = ? AND status = 'IN_PROGRESS' AND " + OVERDUE;
		return JdbcUtil.update(conn, sql, testNo);
	}

	@Override
	public int expireAllOverdue(Connection conn) throws SQLException {
		return JdbcUtil.update(conn, "UPDATE test SET status = 'ENDED', end_reason = 'EXPIRED' WHERE status = 'IN_PROGRESS' AND " + OVERDUE);
	}

	/** 풀이 중 선택값 임시 저장 : 진행 중이고 만료 전일 때만 */
	@Override
	public int saveSelection(Connection conn, long testNo, int questionNo, int selectedIdx) throws SQLException {
		String sql  = "UPDATE test_question SET selected_idx = ? ";
		       sql += " WHERE test_no = ? AND q_no = ? ";
		       sql += "   AND EXISTS (SELECT 1 FROM test t WHERE t.test_no = ? AND t.status = 'IN_PROGRESS' ";
		       sql += "                 AND t.start_at > SYSTIMESTAMP - INTERVAL '2' HOUR) ";
		return JdbcUtil.update(conn, sql, selectedIdx, testNo, questionNo, testNo);
	}

	@Override
	public int gradeQuestion(Connection conn, long testNo, int questionNo, int selectedIdx, boolean correct) throws SQLException {
		String sql = "UPDATE test_question SET selected_idx = ?, is_correct = ? WHERE test_no = ? AND q_no = ?";
		return JdbcUtil.update(conn, sql, selectedIdx, correct ? "Y" : "N", testNo, questionNo);
	}

	/** '진행 중' -> '제출 완료' 로 바꾸는 요청 하나만 성공 */
	@Override
	public int markSubmitted(Connection conn, long testNo, int correctCnt) throws SQLException {
		String sql  = "UPDATE test SET status = 'SUBMITTED', correct_cnt = ?, submit_at = SYSTIMESTAMP ";
		       sql += " WHERE test_no = ? AND status = 'IN_PROGRESS' ";
		return JdbcUtil.update(conn, sql, correctCnt, testNo);
	}
}
