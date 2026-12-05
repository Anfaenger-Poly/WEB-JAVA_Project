package kr.ac.kopo.member.service;

import kr.ac.kopo.member.vo.LoginUser;

/** 로그인 결과 : 실패해도 실패 횟수는 저장(commit)해야 하므로 예외 대신 결과 객체로 돌려줌 */
public class LoginResult {

	private final LoginUser user;
	private final String error;

	private LoginResult(LoginUser user, String error) {
		this.user = user;
		this.error = error;
	}

	public static LoginResult success(LoginUser user) {
		return new LoginResult(user, null);
	}

	public static LoginResult fail(String error) {
		return new LoginResult(null, error);
	}

	public boolean isSuccess() {
		return user != null;
	}

	public LoginUser getUser() {
		return user;
	}

	public String getError() {
		return error;
	}
}
