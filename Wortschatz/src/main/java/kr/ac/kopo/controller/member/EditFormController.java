package kr.ac.kopo.controller.member;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;

/** F-06 회원 정보 수정 폼 (GET /member/editForm.do) */
public class EditFormController extends BaseController {

	private MemberService memberService = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("member", memberService.getMember(loginUser(request).getMemberNo()));
		return VIEW + "/member/editForm.jsp";
	}
}
