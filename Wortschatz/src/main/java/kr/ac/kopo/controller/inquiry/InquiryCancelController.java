package kr.ac.kopo.controller.inquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;

/** F-24 문의 취소 (POST /inquiry/cancel.do) - 확인 창은 JSP 의 confirm() */
public class InquiryCancelController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		service.cancel(loginUser(request).getMemberNo(), paramLong(request, "inqNo"));
		flash(request, "문의를 취소했습니다.");
		return "redirect:/inquiry/list.do";
	}
}
