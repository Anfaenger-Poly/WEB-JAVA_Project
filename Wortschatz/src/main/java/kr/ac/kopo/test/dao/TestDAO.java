package kr.ac.kopo.test.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.test.vo.QuestionVO;
import kr.ac.kopo.test.vo.TestVO;

public interface TestDAO {

	long insertTest(Connection conn, TestVO t) throws SQLException;

	void insertQuestion(Connection conn, QuestionVO q) throws SQLException;

	TestVO findByNo(Connection conn, long testNo) throws SQLException;

	TestVO lockByNo(Connection conn, long testNo) throws SQLException;

	List<QuestionVO> findQuestions(Connection conn, long testNo) throws SQLException;

	List<TestVO> findSubmittedByMember(Connection conn, long memberNo) throws SQLException;

	int endInProgressOfBook(Connection conn, long bookNo, String reason) throws SQLException;

	int expireIfOverdue(Connection conn, long testNo) throws SQLException;

	int expireAllOverdue(Connection conn) throws SQLException;

	int saveSelection(Connection conn, long testNo, int questionNo, int selectedIdx) throws SQLException;

	int gradeQuestion(Connection conn, long testNo, int questionNo, int selectedIdx, boolean correct) throws SQLException;

	int markSubmitted(Connection conn, long testNo, int correctCnt) throws SQLException;

}
