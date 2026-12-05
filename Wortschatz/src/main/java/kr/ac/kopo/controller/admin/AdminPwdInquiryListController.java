package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryService;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryServiceImpl;

/** F-28 비밀번호 문의 목록 (GET /admin/pwdInquiry/list.do?status=&keyword=) */
public class AdminPwdInquiryListController extends BaseController {

	private PwdInquiryService service = new PwdInquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("inquiryList", service.getList(param(request, "status"), param(request, "keyword")));
		return VIEW + "/admin/pwdInquiryList.jsp";
	}
}
