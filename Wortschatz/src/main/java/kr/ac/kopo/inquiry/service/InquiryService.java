package kr.ac.kopo.inquiry.service;

import java.util.List;
import kr.ac.kopo.inquiry.vo.InquiryVO;
import kr.ac.kopo.word.vo.WordVO;

public interface InquiryService {

	void register(long memberNo, String word, String pos, String meaning, String reason);

	List<InquiryVO> getMyList(long memberNo);

	InquiryVO getMyInquiry(long memberNo, long inqNo);

	void cancel(long memberNo, long inqNo);

	List<InquiryVO> getAll(String status);

	InquiryVO getInquiry(long inqNo);

	void startProcessing(long inqNo, String adminId);

	void complete(long inqNo, String adminId, String answer, long existingWordNo, WordVO newWord);

	void reject(long inqNo, String adminId, String reason);

}
