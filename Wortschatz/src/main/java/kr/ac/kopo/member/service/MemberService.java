package kr.ac.kopo.member.service;

import java.util.List;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.member.vo.MemberVO;

public interface MemberService {

	void join(String id, String pwd, String pwd2, String name, String email, int question, String answer);

	LoginResult login(String id, String pwd, String ip);

	boolean isSessionValid(LoginUser user);

	MemberVO getMember(long memberNo);

	boolean updateProfile(LoginUser user, String currentPwd, String newPwd, String newPwd2, String name, String email, int question, String answer);

	void changePasswordFromTemp(LoginUser user, String tempPwd, String newPwd, String newPwd2);

	void withdraw(LoginUser user, String pwd);

	List<MemberVO> searchMembers(String keyword);

	MemberVO getMemberDetail(long memberNo);

	void forceDelete(String adminId, long memberNo);

}
