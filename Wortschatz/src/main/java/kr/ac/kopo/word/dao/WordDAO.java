package kr.ac.kopo.word.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.word.vo.WordVO;

public interface WordDAO {

	List<WordVO> search(Connection conn, String keyword, String pos, int offset, int size) throws SQLException;

	long count(Connection conn, String keyword, String pos) throws SQLException;

	WordVO findByNo(Connection conn, long wordNo) throws SQLException;

	WordVO findByWordAndPos(Connection conn, String word, String pos) throws SQLException;

	List<WordVO> findAll(Connection conn) throws SQLException;

	long insert(Connection conn, WordVO w) throws SQLException;

	int update(Connection conn, WordVO w) throws SQLException;

	int delete(Connection conn, long wordNo) throws SQLException;

	long countBooksContaining(Connection conn, long wordNo) throws SQLException;

}
