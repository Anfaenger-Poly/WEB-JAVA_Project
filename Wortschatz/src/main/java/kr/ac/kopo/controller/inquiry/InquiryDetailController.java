package kr.ac.kopo.controller.inquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;

/** F-23 내 문의 상세 (GET /inquiry/detail.do?inqNo=) */
public class InquiryDetailController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("inquiry", service.getMyInquiry(loginUser(request).getMemberNo(), paramLong(request, "inqNo")));
		return VIEW + "/inquiry/detail.jsp";
	}
}
