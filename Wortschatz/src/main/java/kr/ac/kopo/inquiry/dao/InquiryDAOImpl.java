package kr.ac.kopo.inquiry.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.inquiry.vo.InquiryVO;
import kr.ac.kopo.util.JdbcUtil;

public class InquiryDAOImpl implements InquiryDAO {

	private static final String COLUMNS =
			"i.inq_no, i.member_no, m.id AS member_id, i.word, i.pos, i.meaning, i.reason, i.status, i.answer, "
			+ "i.admin_id, i.word_no, TO_CHAR(i.reg_date, 'YYYY-MM-DD') AS reg_date, "
			+ "TO_CHAR(i.processed_at, 'YYYY-MM-DD') AS processed_at ";

	private static final String FROM = " FROM inquiry i JOIN member m ON m.member_no = i.member_no ";

	private InquiryVO map(ResultSet rs) throws SQLException {
		InquiryVO v = new InquiryVO();
		v.setInqNo(rs.getLong("inq_no"));
		v.setMemberNo(rs.getLong("member_no"));
		v.setMemberId(rs.getString("member_id"));
		v.setWord(rs.getString("word"));
		v.setPos(rs.getString("pos"));
		v.setMeaning(rs.getString("meaning"));
		v.setReason(rs.getString("reason"));
		v.setStatus(rs.getString("status"));
		v.setAnswer(rs.getString("answer"));
		v.setAdminId(rs.getString("admin_id"));
		long w = rs.getLong("word_no");
		v.setWordNo(rs.wasNull() ? null : w);
		v.setRegDate(rs.getString("reg_date"));
		v.setProcessedAt(rs.getString("processed_at"));
		return v;
	}

	@Override
	public long insert(Connection conn, InquiryVO v) throws SQLException {
		long no = JdbcUtil.nextVal(conn, "seq_inq_no");
		String sql  = "INSERT INTO inquiry(inq_no, member_no, word, pos, meaning, reason) ";
		       sql += "VALUES (?, ?, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, no, v.getMemberNo(), v.getWord(), v.getPos(), v.getMeaning(), v.getReason());
		return no;
	}

	@Override
	public List<InquiryVO> findByMember(Connection conn, long memberNo) throws SQLException {
		String sql = "SELECT " + COLUMNS + FROM + " WHERE i.member_no = ? ORDER BY i.reg_date DESC, i.inq_no DESC";
		return JdbcUtil.queryList(conn, sql, this::map, memberNo);
	}

	@Override
	public List<InquiryVO> findAll(Connection conn, String status) throws SQLException {
		String sql = "SELECT " + COLUMNS + FROM + " WHERE (? IS NULL OR i.status = ?) ORDER BY i.reg_date DESC, i.inq_no DESC";
		return JdbcUtil.queryList(conn, sql, this::map, status, status);
	}

	@Override
	public InquiryVO findByNo(Connection conn, long inqNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + FROM + " WHERE i.inq_no = ?", this::map, inqNo);
	}

	/** 취소 : 본인 문의이고 '접수' 상태일 때만 삭제 */
	@Override
	public int deleteIfReceived(Connection conn, long inqNo, long memberNo) throws SQLException {
		return JdbcUtil.update(conn, "DELETE FROM inquiry WHERE inq_no = ? AND member_no = ? AND status = 'RECEIVED'", inqNo, memberNo);
	}

	/** 접수 -> 처리 중 */
	@Override
	public int startProcessing(Connection conn, long inqNo, String adminId) throws SQLException {
		String sql = "UPDATE inquiry SET status = 'PROCESSING', admin_id = ? WHERE inq_no = ? AND status = 'RECEIVED'";
		return JdbcUtil.update(conn, sql, adminId, inqNo);
	}

	/** 처리 중 -> 완료 / 반려 (현재 상태가 예상한 상태일 때만) */
	@Override
	public int finish(Connection conn, long inqNo, String newStatus, String answer, String adminId, Long wordNo) throws SQLException {
		String sql  = "UPDATE inquiry SET status = ?, answer = ?, admin_id = ?, word_no = ?, processed_at = SYSDATE ";
		       sql += " WHERE inq_no = ? AND status = 'PROCESSING' ";
		return JdbcUtil.update(conn, sql, newStatus, answer, adminId, wordNo, inqNo);
	}
}
