package kr.ac.kopo.controller.member;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;
import kr.ac.kopo.util.ServiceException;

/** F-07 회원 탈퇴 (POST /member/withdraw.do) - 확인 창은 JSP 에서 confirm() */
public class WithdrawController extends BaseController {

	private MemberService memberService = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		try {
			memberService.withdraw(loginUser(request), param(request, "password"));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/member/withdrawForm.jsp";
		}
		request.getSession().invalidate();
		request.getSession().setAttribute("flashMsg", "탈퇴가 완료되었습니다. 이용해 주셔서 감사합니다.");
		return "redirect:/login.do";
	}
}
