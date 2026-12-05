package kr.ac.kopo.wordbook.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.word.vo.WordVO;
import kr.ac.kopo.wordbook.vo.WordbookVO;

public interface WordbookDAO {

	long insert(Connection conn, WordbookVO b) throws SQLException;

	List<WordbookVO> findByMember(Connection conn, long memberNo) throws SQLException;

	WordbookVO findByNo(Connection conn, long bookNo) throws SQLException;

	WordbookVO lock(Connection conn, long bookNo) throws SQLException;

	int updateInfo(Connection conn, long bookNo, long memberNo, String name, String description) throws SQLException;

	int delete(Connection conn, long bookNo, long memberNo) throws SQLException;

	int setPublic(Connection conn, long bookNo, long memberNo) throws SQLException;

	int setPrivate(Connection conn, long bookNo, long memberNo) throws SQLException;

	int privatizeIfEmpty(Connection conn, long bookNo) throws SQLException;

	int privatizeEmptyBooks(Connection conn) throws SQLException;

	List<WordbookVO> findPublic(Connection conn, String keyword, long exceptMemberNo) throws SQLException;

	long countByMember(Connection conn, long memberNo) throws SQLException;

	long countWords(Connection conn, long bookNo) throws SQLException;

	List<WordVO> findWords(Connection conn, long bookNo) throws SQLException;

	boolean containsWord(Connection conn, long bookNo, long wordNo) throws SQLException;

	int insertWord(Connection conn, long bookNo, long wordNo) throws SQLException;

	int deleteWord(Connection conn, long bookNo, long wordNo) throws SQLException;

	int copyWords(Connection conn, long srcBookNo, long newBookNo) throws SQLException;

}
