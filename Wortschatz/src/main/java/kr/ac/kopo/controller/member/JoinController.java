package kr.ac.kopo.controller.member;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;

/** F-03 회원가입 (POST /member/join.do) */
public class JoinController extends BaseController {

	private MemberService memberService = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		try {
			memberService.join(
					param(request, "id"),
					param(request, "password"),
					param(request, "password2"),
					param(request, "name"),
					param(request, "email"),
					TextUtil.parseInt(request.getParameter("secQuestion"), 0),
					param(request, "secAnswer"));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/member/joinForm.jsp";          // 입력값(비밀번호 제외)은 ${param.xxx} 로 다시 표시
		}
		flash(request, "회원가입이 완료되었습니다. 로그인해 주세요.");
		return "redirect:/login.do";
	}
}
