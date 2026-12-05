package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;

/** F-33 단어 추가 문의 상세 (GET /admin/inquiry/detail.do?inqNo=) */
public class AdminInquiryDetailController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("inquiry", service.getInquiry(paramLong(request, "inqNo")));
		return VIEW + "/admin/inquiryDetail.jsp";
	}
}
