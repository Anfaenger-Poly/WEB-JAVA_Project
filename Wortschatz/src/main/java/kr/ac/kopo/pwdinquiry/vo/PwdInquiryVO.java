package kr.ac.kopo.pwdinquiry.vo;

import kr.ac.kopo.util.StatusName;

public class PwdInquiryVO {

	private long pinqNo;           // 내부 순번 (회원에게는 보여 주지 않음)
	private long memberNo;
	private String id;
	private long identityVer;
	private Long issueNo;
	private String inputName;
	private String inputEmail;
	private String status;
	private String answer;
	private String tempPwdEnc;
	private String tempViewed;     // Y / N
	private String adminId;
	private String regDate;
	private String processedAt;
	private boolean answerExpired; // 처리 후 7일 경과
	private boolean stillMatches;  // (관리자 화면) 입력값이 현재 가입 정보와 아직 일치하는지

	public String getStatusName() {
		return StatusName.of(status);
	}

	/** '임시 비밀번호 보기' 버튼을 보여 줄지 */
	public boolean isCanViewTemp() {
		return "DONE".equals(status) && "N".equals(tempViewed) && tempPwdEnc != null;
	}

	public long getPinqNo() { return pinqNo; }
	public void setPinqNo(long pinqNo) { this.pinqNo = pinqNo; }
	public long getMemberNo() { return memberNo; }
	public void setMemberNo(long memberNo) { this.memberNo = memberNo; }
	public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public long getIdentityVer() { return identityVer; }
	public void setIdentityVer(long identityVer) { this.identityVer = identityVer; }
	public Long getIssueNo() { return issueNo; }
	public void setIssueNo(Long issueNo) { this.issueNo = issueNo; }
	public String getInputName() { return inputName; }
	public void setInputName(String inputName) { this.inputName = inputName; }
	public String getInputEmail() { return inputEmail; }
	public void setInputEmail(String inputEmail) { this.inputEmail = inputEmail; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getAnswer() { return answer; }
	public void setAnswer(String answer) { this.answer = answer; }
	public String getTempPwdEnc() { return tempPwdEnc; }
	public void setTempPwdEnc(String tempPwdEnc) { this.tempPwdEnc = tempPwdEnc; }
	public String getTempViewed() { return tempViewed; }
	public void setTempViewed(String tempViewed) { this.tempViewed = tempViewed; }
	public String getAdminId() { return adminId; }
	public void setAdminId(String adminId) { this.adminId = adminId; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
	public String getProcessedAt() { return processedAt; }
	public void setProcessedAt(String processedAt) { this.processedAt = processedAt; }
	public boolean isAnswerExpired() { return answerExpired; }
	public void setAnswerExpired(boolean answerExpired) { this.answerExpired = answerExpired; }
	public boolean isStillMatches() { return stillMatches; }
	public void setStillMatches(boolean stillMatches) { this.stillMatches = stillMatches; }
}
