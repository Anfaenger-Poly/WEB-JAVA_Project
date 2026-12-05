package kr.ac.kopo.controller.inquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;

/** F-23 내 문의 목록 (GET /inquiry/list.do) */
public class InquiryListController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("inquiryList", service.getMyList(loginUser(request).getMemberNo()));
		return VIEW + "/inquiry/list.jsp";
	}
}
