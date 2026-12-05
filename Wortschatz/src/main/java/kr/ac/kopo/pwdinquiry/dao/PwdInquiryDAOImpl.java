package kr.ac.kopo.pwdinquiry.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.pwdinquiry.vo.PwdInquiryVO;
import kr.ac.kopo.util.JdbcUtil;

public class PwdInquiryDAOImpl implements PwdInquiryDAO {

	private static final String COLUMNS =
			"pinq_no, member_no, id, identity_ver, issue_no, input_name, input_email, status, answer, "
			+ "temp_pwd_enc, temp_viewed, admin_id, "
			+ "TO_CHAR(reg_date, 'YYYY-MM-DD HH24:MI') AS reg_date, "
			+ "TO_CHAR(processed_at, 'YYYY-MM-DD HH24:MI') AS processed_at, "
			+ "CASE WHEN processed_at <= SYSTIMESTAMP - INTERVAL '7' DAY THEN 1 ELSE 0 END AS answer_expired ";

	private PwdInquiryVO map(ResultSet rs) throws SQLException {
		PwdInquiryVO v = new PwdInquiryVO();
		v.setPinqNo(rs.getLong("pinq_no"));
		v.setMemberNo(rs.getLong("member_no"));
		v.setId(rs.getString("id"));
		v.setIdentityVer(rs.getLong("identity_ver"));
		long issue = rs.getLong("issue_no");
		v.setIssueNo(rs.wasNull() ? null : issue);
		v.setInputName(rs.getString("input_name"));
		v.setInputEmail(rs.getString("input_email"));
		v.setStatus(rs.getString("status"));
		v.setAnswer(rs.getString("answer"));
		v.setTempPwdEnc(rs.getString("temp_pwd_enc"));
		v.setTempViewed(rs.getString("temp_viewed"));
		v.setAdminId(rs.getString("admin_id"));
		v.setRegDate(rs.getString("reg_date"));
		v.setProcessedAt(rs.getString("processed_at"));
		v.setAnswerExpired(rs.getInt("answer_expired") == 1);
		return v;
	}

	@Override
	public void insert(Connection conn, PwdInquiryVO v, String lookupHash) throws SQLException {
		String sql  = "INSERT INTO pwd_inquiry(pinq_no, member_no, id, identity_ver, input_name, input_email, lookup_hash) ";
		       sql += "VALUES (seq_pwd_inq_no.NEXTVAL, ?, ?, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, v.getMemberNo(), v.getId(), v.getIdentityVer(), v.getInputName(), v.getInputEmail(), lookupHash);
	}

	@Override
	public boolean hasActive(Connection conn, long memberNo) throws SQLException {
		String sql = "SELECT COUNT(*) FROM pwd_inquiry WHERE member_no = ? AND status IN ('RECEIVED', 'PROCESSING')";
		return JdbcUtil.queryLong(conn, sql, memberNo) > 0;
	}

	/** 답변 조회 : 아이디·이름·조회용 문의번호(해시)가 모두 같은 문의 */
	@Override
	public PwdInquiryVO findForLookup(Connection conn, String id, String name, String lookupHash) throws SQLException {
		String sql = "SELECT " + COLUMNS + " FROM pwd_inquiry WHERE id = ? AND input_name = ? AND lookup_hash = ?";
		return JdbcUtil.queryOne(conn, sql, this::map, id, name, lookupHash);
	}

	@Override
	public PwdInquiryVO findByNo(Connection conn, long pinqNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM pwd_inquiry WHERE pinq_no = ?", this::map, pinqNo);
	}

	@Override
	public PwdInquiryVO lockByNo(Connection conn, long pinqNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM pwd_inquiry WHERE pinq_no = ? FOR UPDATE", this::map, pinqNo);
	}

	/** 관리자 목록 : 상태 필터, 아이디 검색, 접수 최신순 */
	@Override
	public List<PwdInquiryVO> findAll(Connection conn, String status, String idKeyword) throws SQLException {
		String sql  = "SELECT " + COLUMNS + " FROM pwd_inquiry ";
		       sql += " WHERE (? IS NULL OR status = ?) AND (? IS NULL OR INSTR(LOWER(id), LOWER(?)) > 0) ";
		       sql += " ORDER BY pwd_inquiry.reg_date DESC, pinq_no DESC ";
		return JdbcUtil.queryList(conn, sql, this::map, status, status, idKeyword, idKeyword);
	}

	@Override
	public int startProcessing(Connection conn, long pinqNo, String adminId) throws SQLException {
		String sql = "UPDATE pwd_inquiry SET status = 'PROCESSING', admin_id = ? WHERE pinq_no = ? AND status = 'RECEIVED'";
		return JdbcUtil.update(conn, sql, adminId, pinqNo);
	}

	@Override
	public int complete(Connection conn, long pinqNo, String adminId, long issueNo, String tempEnc, String answer) throws SQLException {
		String sql  = "UPDATE pwd_inquiry SET status = 'DONE', admin_id = ?, issue_no = ?, temp_pwd_enc = ?, temp_viewed = 'N', ";
		       sql += "       answer = ?, processed_at = SYSTIMESTAMP ";
		       sql += " WHERE pinq_no = ? AND status = 'PROCESSING' ";
		return JdbcUtil.update(conn, sql, adminId, issueNo, tempEnc, answer, pinqNo);
	}

	@Override
	public int reject(Connection conn, long pinqNo, String adminId, String answer) throws SQLException {
		String sql  = "UPDATE pwd_inquiry SET status = 'REJECTED', admin_id = ?, answer = ?, processed_at = SYSTIMESTAMP ";
		       sql += " WHERE pinq_no = ? AND status = 'PROCESSING' ";
		return JdbcUtil.update(conn, sql, adminId, answer, pinqNo);
	}

	/** 같은 회원의 이전 문의에 남은 표시용 임시 비밀번호 폐기 */
	@Override
	public int clearDisplayOfMember(Connection conn, long memberNo) throws SQLException {
		return JdbcUtil.update(conn, "UPDATE pwd_inquiry SET temp_pwd_enc = NULL WHERE member_no = ? AND temp_pwd_enc IS NOT NULL", memberNo);
	}

	/** 비밀번호·본인확인 정보 변경 시 접수·처리 중 문의 무효화 (시스템 사유의 반려) */
	@Override
	public int invalidateActive(Connection conn, long memberNo, String reason) throws SQLException {
		String sql  = "UPDATE pwd_inquiry SET status = 'REJECTED', answer = ?, admin_id = 'SYSTEM', processed_at = SYSTIMESTAMP ";
		       sql += " WHERE member_no = ? AND status IN ('RECEIVED', 'PROCESSING') ";
		return JdbcUtil.update(conn, sql, reason, memberNo);
	}

	/** 임시 비밀번호 1회 공개 : '미확인' -> '확인함' 으로 바꾸는 요청 하나만 성공, 값은 같은 처리에서 삭제 */
	@Override
	public int markViewed(Connection conn, long pinqNo) throws SQLException {
		String sql  = "UPDATE pwd_inquiry SET temp_viewed = 'Y', temp_pwd_enc = NULL ";
		       sql += " WHERE pinq_no = ? AND temp_viewed = 'N' AND temp_pwd_enc IS NOT NULL ";
		return JdbcUtil.update(conn, sql, pinqNo);
	}

	/** 발급 후 1일이 지난 표시용 값 삭제 */
	@Override
	public int clearExpiredDisplay(Connection conn) throws SQLException {
		String sql = "UPDATE pwd_inquiry SET temp_pwd_enc = NULL WHERE temp_pwd_enc IS NOT NULL AND processed_at <= SYSTIMESTAMP - INTERVAL '1' DAY";
		return JdbcUtil.update(conn, sql);
	}

	/** 처리 후 7일이 지난 관리자 답변 폐기 */
	@Override
	public int discardOldAnswers(Connection conn) throws SQLException {
		String sql = "UPDATE pwd_inquiry SET answer = NULL, temp_pwd_enc = NULL WHERE answer IS NOT NULL AND processed_at <= SYSTIMESTAMP - INTERVAL '7' DAY";
		return JdbcUtil.update(conn, sql);
	}
}
