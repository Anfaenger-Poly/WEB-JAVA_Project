package kr.ac.kopo.pwdinquiry.service;

import java.util.List;
import kr.ac.kopo.pwdinquiry.vo.PwdInquiryVO;

public interface PwdInquiryService {

	String submit(String id, String name, String email, int question, String answer, String ip);

	PwdInquiryVO lookup(String id, String name, String lookupNo, String ip);

	String revealTemp(long pinqNo);

	List<PwdInquiryVO> getList(String status, String idKeyword);

	PwdInquiryVO getDetail(long pinqNo);

	void startProcessing(long pinqNo, String adminId);

	void issueTempPassword(long pinqNo, String adminId);

	void reject(long pinqNo, String adminId, String reason);

}
