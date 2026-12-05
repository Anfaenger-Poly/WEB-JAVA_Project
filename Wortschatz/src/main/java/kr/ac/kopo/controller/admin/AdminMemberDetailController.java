package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;

/** F-27 회원 상세 조회 (GET /admin/member/detail.do?memberNo=) */
public class AdminMemberDetailController extends BaseController {

	private MemberService service = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("member", service.getMemberDetail(paramLong(request, "memberNo")));
		return VIEW + "/admin/memberDetail.jsp";
	}
}
