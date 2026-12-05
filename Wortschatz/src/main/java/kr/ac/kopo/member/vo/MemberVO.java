package kr.ac.kopo.member.vo;

import java.sql.Timestamp;

public class MemberVO {

	private long memberNo;
	private String id;
	private String passwordHash;
	private String name;
	private String email;
	private Integer secQuestion;
	private String secAnswerHash;
	private String role;
	private long identityVer;
	private long credVer;
	private long sessionVer;
	private String tempPwdHash;
	private Timestamp tempPwdExpire;
	private Long tempIssueNo;
	private boolean tempValid;      // 임시 비밀번호가 있고 아직 만료 전인지 (DB 시각 기준)
	private String regDate;
	private long bookCount;         // 관리자 회원 상세 : 만든 단어집 수

	public boolean isAdmin() {
		return "ADMIN".equals(role);
	}

	public long getMemberNo() { return memberNo; }
	public void setMemberNo(long memberNo) { this.memberNo = memberNo; }
	public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public Integer getSecQuestion() { return secQuestion; }
	public void setSecQuestion(Integer secQuestion) { this.secQuestion = secQuestion; }
	public String getSecAnswerHash() { return secAnswerHash; }
	public void setSecAnswerHash(String secAnswerHash) { this.secAnswerHash = secAnswerHash; }
	public String getRole() { return role; }
	public void setRole(String role) { this.role = role; }
	public long getIdentityVer() { return identityVer; }
	public void setIdentityVer(long identityVer) { this.identityVer = identityVer; }
	public long getCredVer() { return credVer; }
	public void setCredVer(long credVer) { this.credVer = credVer; }
	public long getSessionVer() { return sessionVer; }
	public void setSessionVer(long sessionVer) { this.sessionVer = sessionVer; }
	public String getTempPwdHash() { return tempPwdHash; }
	public void setTempPwdHash(String tempPwdHash) { this.tempPwdHash = tempPwdHash; }
	public Timestamp getTempPwdExpire() { return tempPwdExpire; }
	public void setTempPwdExpire(Timestamp tempPwdExpire) { this.tempPwdExpire = tempPwdExpire; }
	public Long getTempIssueNo() { return tempIssueNo; }
	public void setTempIssueNo(Long tempIssueNo) { this.tempIssueNo = tempIssueNo; }
	public boolean isTempValid() { return tempValid; }
	public void setTempValid(boolean tempValid) { this.tempValid = tempValid; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
	public long getBookCount() { return bookCount; }
	public void setBookCount(long bookCount) { this.bookCount = bookCount; }
}
