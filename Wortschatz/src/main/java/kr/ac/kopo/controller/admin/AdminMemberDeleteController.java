package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;

/**
 * F-25 회원 강제 탈퇴 (POST /admin/member/delete.do  memberNo)
 * 대상은 회원 번호로 확정 -> 같은 아이디로 다시 가입한 새 계정이 지워지지 않음
 */
public class AdminMemberDeleteController extends BaseController {

	private MemberService service = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		service.forceDelete(loginUser(request).getId(), paramLong(request, "memberNo"));
		flash(request, "회원을 강제 탈퇴 처리했습니다.");
		return "redirect:/admin/member/list.do";
	}
}
