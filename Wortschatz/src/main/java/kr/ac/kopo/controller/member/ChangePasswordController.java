package kr.ac.kopo.controller.member;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.util.ServiceException;

/** 임시 비밀번호 세션의 비밀번호 강제 변경 (POST /member/changePassword.do) */
public class ChangePasswordController extends BaseController {

	private MemberService memberService = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		LoginUser user = loginUser(request);
		if (!user.isTempMode()) {
			return "redirect:/member/editForm.do";
		}
		try {
			memberService.changePasswordFromTemp(user,
					param(request, "currentPassword"),
					param(request, "newPassword"),
					param(request, "newPassword2"));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/member/changePasswordForm.jsp";
		}
		request.changeSessionId();
		request.getSession().setAttribute("loginUser", user);
		flash(request, "새 비밀번호로 변경했습니다.");
		return "redirect:/wordbook/myList.do";
	}
}
