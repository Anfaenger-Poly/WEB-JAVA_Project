package kr.ac.kopo.pwdinquiry.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.pwdinquiry.vo.PwdInquiryVO;

public interface PwdInquiryDAO {

	void insert(Connection conn, PwdInquiryVO v, String lookupHash) throws SQLException;

	boolean hasActive(Connection conn, long memberNo) throws SQLException;

	PwdInquiryVO findForLookup(Connection conn, String id, String name, String lookupHash) throws SQLException;

	PwdInquiryVO findByNo(Connection conn, long pinqNo) throws SQLException;

	PwdInquiryVO lockByNo(Connection conn, long pinqNo) throws SQLException;

	List<PwdInquiryVO> findAll(Connection conn, String status, String idKeyword) throws SQLException;

	int startProcessing(Connection conn, long pinqNo, String adminId) throws SQLException;

	int complete(Connection conn, long pinqNo, String adminId, long issueNo, String tempEnc, String answer) throws SQLException;

	int reject(Connection conn, long pinqNo, String adminId, String answer) throws SQLException;

	int clearDisplayOfMember(Connection conn, long memberNo) throws SQLException;

	int invalidateActive(Connection conn, long memberNo, String reason) throws SQLException;

	int markViewed(Connection conn, long pinqNo) throws SQLException;

	int clearExpiredDisplay(Connection conn) throws SQLException;

	int discardOldAnswers(Connection conn) throws SQLException;

}
