package kr.ac.kopo.inquiry.vo;

import kr.ac.kopo.util.StatusName;

public class InquiryVO {

	private long inqNo;
	private long memberNo;
	private String memberId;
	private String word;
	private String pos;
	private String meaning;
	private String reason;
	private String status;     // RECEIVED / PROCESSING / DONE / REJECTED
	private String answer;
	private String adminId;
	private Long wordNo;
	private String regDate;
	private String processedAt;

	public String getStatusName() {
		return StatusName.of(status);
	}

	public long getInqNo() { return inqNo; }
	public void setInqNo(long inqNo) { this.inqNo = inqNo; }
	public long getMemberNo() { return memberNo; }
	public void setMemberNo(long memberNo) { this.memberNo = memberNo; }
	public String getMemberId() { return memberId; }
	public void setMemberId(String memberId) { this.memberId = memberId; }
	public String getWord() { return word; }
	public void setWord(String word) { this.word = word; }
	public String getPos() { return pos; }
	public void setPos(String pos) { this.pos = pos; }
	public String getMeaning() { return meaning; }
	public void setMeaning(String meaning) { this.meaning = meaning; }
	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getAnswer() { return answer; }
	public void setAnswer(String answer) { this.answer = answer; }
	public String getAdminId() { return adminId; }
	public void setAdminId(String adminId) { this.adminId = adminId; }
	public Long getWordNo() { return wordNo; }
	public void setWordNo(Long wordNo) { this.wordNo = wordNo; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
	public String getProcessedAt() { return processedAt; }
	public void setProcessedAt(String processedAt) { this.processedAt = processedAt; }
}
