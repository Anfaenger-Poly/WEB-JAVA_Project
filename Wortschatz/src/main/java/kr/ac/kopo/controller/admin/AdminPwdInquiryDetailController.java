package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryService;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryServiceImpl;

/** F-28 비밀번호 문의 상세 (GET /admin/pwdInquiry/detail.do?pinqNo=) */
public class AdminPwdInquiryDetailController extends BaseController {

	private PwdInquiryService service = new PwdInquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("inquiry", service.getDetail(paramLong(request, "pinqNo")));
		return VIEW + "/admin/pwdInquiryDetail.jsp";
	}
}
