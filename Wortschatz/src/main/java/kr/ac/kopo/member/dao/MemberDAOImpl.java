package kr.ac.kopo.member.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.member.vo.MemberVO;
import kr.ac.kopo.util.JdbcUtil;

public class MemberDAOImpl implements MemberDAO {

	private static final String COLUMNS =
			"member_no, id, password_hash, name, email, sec_question, sec_answer_hash, role, "
			+ "identity_ver, cred_ver, session_ver, temp_pwd_hash, temp_pwd_expire, temp_issue_no, "
			+ "CASE WHEN temp_pwd_hash IS NOT NULL AND temp_pwd_expire > SYSTIMESTAMP THEN 1 ELSE 0 END AS temp_valid, "
			+ "TO_CHAR(reg_date, 'YYYY-MM-DD') AS reg_date ";

	private MemberVO map(ResultSet rs) throws SQLException {
		MemberVO m = new MemberVO();
		m.setMemberNo(rs.getLong("member_no"));
		m.setId(rs.getString("id"));
		m.setPasswordHash(rs.getString("password_hash"));
		m.setName(rs.getString("name"));
		m.setEmail(rs.getString("email"));
		int q = rs.getInt("sec_question");
		m.setSecQuestion(rs.wasNull() ? null : q);
		m.setSecAnswerHash(rs.getString("sec_answer_hash"));
		m.setRole(rs.getString("role"));
		m.setIdentityVer(rs.getLong("identity_ver"));
		m.setCredVer(rs.getLong("cred_ver"));
		m.setSessionVer(rs.getLong("session_ver"));
		m.setTempPwdHash(rs.getString("temp_pwd_hash"));
		m.setTempPwdExpire(rs.getTimestamp("temp_pwd_expire"));
		long issue = rs.getLong("temp_issue_no");
		m.setTempIssueNo(rs.wasNull() ? null : issue);
		m.setTempValid(rs.getInt("temp_valid") == 1);
		m.setRegDate(rs.getString("reg_date"));
		return m;
	}

	@Override
	public long insert(Connection conn, MemberVO m) throws SQLException {
		long no = JdbcUtil.nextVal(conn, "seq_member_no");
		String sql  = "INSERT INTO member(member_no, id, password_hash, name, email, sec_question, sec_answer_hash) ";
		       sql += "VALUES (?, ?, ?, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, no, m.getId(), m.getPasswordHash(), m.getName(), m.getEmail(),
				m.getSecQuestion(), m.getSecAnswerHash());
		return no;
	}

	@Override
	public boolean existsId(Connection conn, String id) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT COUNT(*) FROM member WHERE id = ?", id) > 0;
	}

	@Override
	public MemberVO findById(Connection conn, String id) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM member WHERE id = ?", this::map, id);
	}

	@Override
	public MemberVO findByNo(Connection conn, long memberNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM member WHERE member_no = ?", this::map, memberNo);
	}

	@Override
	public MemberVO lockByNo(Connection conn, long memberNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM member WHERE member_no = ? FOR UPDATE", this::map, memberNo);
	}

	@Override
	public long findCredVer(Connection conn, long memberNo) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT cred_ver FROM member WHERE member_no = ?", memberNo);
	}

	/**
	 * 비밀번호 변경 확정 : 기존 비밀번호 교체 + 임시 비밀번호 폐기 + 자격증명/세션 버전 증가
	 * 확정 시점에 자격증명 버전이 검증 때와 같을 때만 변경
	 */
	@Override
	public int updatePassword(Connection conn, long memberNo, long expectedCredVer, String newHash) throws SQLException {
		String sql  = "UPDATE member SET password_hash = ?, temp_pwd_hash = NULL, temp_pwd_expire = NULL, temp_issue_no = NULL, ";
		       sql += "       cred_ver = cred_ver + 1, session_ver = session_ver + 1 ";
		       sql += " WHERE member_no = ? AND cred_ver = ? ";
		return JdbcUtil.update(conn, sql, newHash, memberNo, expectedCredVer);
	}

	/** 임시 비밀번호 세션의 강제 변경 : 발급 번호와 만료를 확정 시점에 다시 확인 */
	@Override
	public int updatePasswordFromTemp(Connection conn, long memberNo, long expectedCredVer, long issueNo, String newHash) throws SQLException {
		String sql  = "UPDATE member SET password_hash = ?, temp_pwd_hash = NULL, temp_pwd_expire = NULL, temp_issue_no = NULL, ";
		       sql += "       cred_ver = cred_ver + 1, session_ver = session_ver + 1 ";
		       sql += " WHERE member_no = ? AND cred_ver = ? AND temp_issue_no = ? AND temp_pwd_expire > SYSTIMESTAMP ";
		return JdbcUtil.update(conn, sql, newHash, memberNo, expectedCredVer, issueNo);
	}

	/** 이름·이메일·보안 질문·답 변경 : 본인확인 정보 버전 증가 */
	@Override
	public int updateIdentity(Connection conn, long memberNo, String name, String email, Integer question, String answerHash) throws SQLException {
		String sql  = "UPDATE member SET name = ?, email = ?, sec_question = ?, sec_answer_hash = ?, identity_ver = identity_ver + 1 ";
		       sql += " WHERE member_no = ? ";
		return JdbcUtil.update(conn, sql, name, email, question, answerHash, memberNo);
	}

	/** 현재 임시 자격증명 폐기 (임시 세션도 발급 번호가 사라져 종료됨) */
	@Override
	public int clearTemp(Connection conn, long memberNo) throws SQLException {
		String sql = "UPDATE member SET temp_pwd_hash = NULL, temp_pwd_expire = NULL, temp_issue_no = NULL WHERE member_no = ?";
		return JdbcUtil.update(conn, sql, memberNo);
	}

	/**
	 * 임시 비밀번호 발급 (병행 자격증명) : 기존 비밀번호는 그대로, 1일 뒤 만료
	 * 일반 회원이고 본인확인 정보 버전이 문의 접수 때와 같을 때만
	 */
	@Override
	public int issueTemp(Connection conn, long memberNo, long expectedIdentityVer, String tempHash, long issueNo) throws SQLException {
		String sql  = "UPDATE member SET temp_pwd_hash = ?, temp_pwd_expire = SYSTIMESTAMP + INTERVAL '1' DAY, ";
		       sql += "       temp_issue_no = ?, cred_ver = cred_ver + 1 ";
		       sql += " WHERE member_no = ? AND role = 'USER' AND identity_ver = ? ";
		return JdbcUtil.update(conn, sql, tempHash, issueNo, memberNo, expectedIdentityVer);
	}

	@Override
	public int delete(Connection conn, long memberNo) throws SQLException {
		// 단어집, 항목, 오답, 시험, 문의, 비밀번호 문의는 FK ON DELETE CASCADE 로 함께 삭제
		return JdbcUtil.update(conn, "DELETE FROM member WHERE member_no = ?", memberNo);
	}

	@Override
	public int deleteUserOnly(Connection conn, long memberNo) throws SQLException {
		return JdbcUtil.update(conn, "DELETE FROM member WHERE member_no = ? AND role = 'USER'", memberNo);
	}

	@Override
	public List<MemberVO> search(Connection conn, String keyword) throws SQLException {
		String sql  = "SELECT " + COLUMNS + " FROM member ";
		       sql += " WHERE (? IS NULL OR INSTR(LOWER(id), LOWER(?)) > 0 OR INSTR(name, ?) > 0) ";
		       sql += " ORDER BY member.reg_date DESC, member_no DESC ";
		return JdbcUtil.queryList(conn, sql, this::map, keyword, keyword, keyword);
	}

	@Override
	public int clearExpiredTemp(Connection conn) throws SQLException {
		String sql  = "UPDATE member SET temp_pwd_hash = NULL, temp_pwd_expire = NULL, temp_issue_no = NULL ";
		       sql += " WHERE temp_pwd_expire <= SYSTIMESTAMP ";
		return JdbcUtil.update(conn, sql);
	}
}
