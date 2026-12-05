package kr.ac.kopo.member.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.member.vo.MemberVO;

public interface MemberDAO {

	long insert(Connection conn, MemberVO m) throws SQLException;

	boolean existsId(Connection conn, String id) throws SQLException;

	MemberVO findById(Connection conn, String id) throws SQLException;

	MemberVO findByNo(Connection conn, long memberNo) throws SQLException;

	MemberVO lockByNo(Connection conn, long memberNo) throws SQLException;

	long findCredVer(Connection conn, long memberNo) throws SQLException;

	int updatePassword(Connection conn, long memberNo, long expectedCredVer, String newHash) throws SQLException;

	int updatePasswordFromTemp(Connection conn, long memberNo, long expectedCredVer, long issueNo, String newHash) throws SQLException;

	int updateIdentity(Connection conn, long memberNo, String name, String email, Integer question, String answerHash) throws SQLException;

	int clearTemp(Connection conn, long memberNo) throws SQLException;

	int issueTemp(Connection conn, long memberNo, long expectedIdentityVer, String tempHash, long issueNo) throws SQLException;

	int delete(Connection conn, long memberNo) throws SQLException;

	int deleteUserOnly(Connection conn, long memberNo) throws SQLException;

	List<MemberVO> search(Connection conn, String keyword) throws SQLException;

	int clearExpiredTemp(Connection conn) throws SQLException;

}
