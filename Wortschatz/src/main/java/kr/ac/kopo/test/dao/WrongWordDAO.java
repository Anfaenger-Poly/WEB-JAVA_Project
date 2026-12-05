package kr.ac.kopo.test.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.test.vo.WrongWordVO;
import kr.ac.kopo.word.vo.WordVO;

public interface WrongWordDAO {

	List<WrongWordVO> findByBook(Connection conn, long bookNo) throws SQLException;

	List<WordVO> findWrongWords(Connection conn, long bookNo) throws SQLException;

	int recordWrong(Connection conn, long bookNo, long wordNo) throws SQLException;

	int resolve(Connection conn, long bookNo, long wordNo) throws SQLException;

}
