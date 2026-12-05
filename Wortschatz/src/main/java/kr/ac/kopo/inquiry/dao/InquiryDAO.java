package kr.ac.kopo.inquiry.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import kr.ac.kopo.inquiry.vo.InquiryVO;

public interface InquiryDAO {

	long insert(Connection conn, InquiryVO v) throws SQLException;

	List<InquiryVO> findByMember(Connection conn, long memberNo) throws SQLException;

	List<InquiryVO> findAll(Connection conn, String status) throws SQLException;

	InquiryVO findByNo(Connection conn, long inqNo) throws SQLException;

	int deleteIfReceived(Connection conn, long inqNo, long memberNo) throws SQLException;

	int startProcessing(Connection conn, long inqNo, String adminId) throws SQLException;

	int finish(Connection conn, long inqNo, String newStatus, String answer, String adminId, Long wordNo) throws SQLException;

}
