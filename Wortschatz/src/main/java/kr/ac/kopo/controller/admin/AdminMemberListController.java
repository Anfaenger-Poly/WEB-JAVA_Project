package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;

/** F-26 회원 목록 조회·검색 (GET /admin/member/list.do?keyword=) */
public class AdminMemberListController extends BaseController {

	private MemberService service = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("memberList", service.searchMembers(param(request, "keyword")));
		return VIEW + "/admin/memberList.jsp";
	}
}
