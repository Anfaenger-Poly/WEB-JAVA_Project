package kr.ac.kopo.member.vo;

import java.io.Serializable;

/**
 * 세션에 저장하는 로그인 정보 (session 영역 "loginUser")
 *   - sessionVer  : 로그인 당시 회원의 세션 버전. DB 값과 다르면 세션 무효(다른 곳에서 비밀번호 변경 등)
 *   - tempMode    : 임시 비밀번호로 로그인한 "변경 강제" 세션
 *   - tempIssueNo : 임시 세션이 묶인 발급 번호. 재발급·만료·폐기되면 세션 종료
 */
public class LoginUser implements Serializable {

	private static final long serialVersionUID = 1L;

	private long memberNo;
	private String id;
	private String name;
	private String role;
	private long sessionVer;
	private boolean tempMode;
	private Long tempIssueNo;
	private boolean needSecQuestion;

	public boolean isAdmin() {
		return "ADMIN".equals(role);
	}

	public long getMemberNo() { return memberNo; }
	public void setMemberNo(long memberNo) { this.memberNo = memberNo; }
	public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getRole() { return role; }
	public void setRole(String role) { this.role = role; }
	public long getSessionVer() { return sessionVer; }
	public void setSessionVer(long sessionVer) { this.sessionVer = sessionVer; }
	public boolean isTempMode() { return tempMode; }
	public void setTempMode(boolean tempMode) { this.tempMode = tempMode; }
	public Long getTempIssueNo() { return tempIssueNo; }
	public void setTempIssueNo(Long tempIssueNo) { this.tempIssueNo = tempIssueNo; }
	public boolean isNeedSecQuestion() { return needSecQuestion; }
	public void setNeedSecQuestion(boolean needSecQuestion) { this.needSecQuestion = needSecQuestion; }
}
