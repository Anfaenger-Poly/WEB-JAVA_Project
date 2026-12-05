package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;

/** F-33 단어 추가 문의 목록 (GET /admin/inquiry/list.do?status=) */
public class AdminInquiryListController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("inquiryList", service.getAll(param(request, "status")));
		return VIEW + "/admin/inquiryList.jsp";
	}
}
