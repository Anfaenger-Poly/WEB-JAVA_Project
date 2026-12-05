package kr.ac.kopo.controller.member;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;

/** F-06 회원 정보 수정 (POST /member/edit.do) */
public class EditController extends BaseController {

	private MemberService memberService = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		LoginUser user = loginUser(request);
		boolean passwordChanged;
		try {
			passwordChanged = memberService.updateProfile(user,
					param(request, "currentPassword"),
					param(request, "newPassword"),
					param(request, "newPassword2"),
					param(request, "name"),
					param(request, "email"),
					TextUtil.parseInt(request.getParameter("secQuestion"), 0),
					param(request, "secAnswer"));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			request.setAttribute("member", memberService.getMember(user.getMemberNo()));
			return VIEW + "/member/editForm.jsp";
		}

		if (passwordChanged) {
			// 세션 ID 새로 발급 (다른 로그인 세션은 세션 버전이 달라져 자동 무효)
			request.changeSessionId();
		}
		request.getSession().setAttribute("loginUser", user);
		flash(request, "회원 정보를 수정했습니다.");
		return "redirect:/wordbook/myList.do";
	}
}
