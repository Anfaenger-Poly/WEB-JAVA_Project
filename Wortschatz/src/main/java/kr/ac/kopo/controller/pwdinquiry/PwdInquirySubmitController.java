package kr.ac.kopo.controller.pwdinquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryService;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryServiceImpl;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;

/**
 * F-08 비밀번호 문의 접수 (POST /pwdInquiry/submit.do)
 * 일치 여부와 상관없이 항상 같은 안내와 같은 형식의 문의번호를 한 번만 보여 준다.
 */
public class PwdInquirySubmitController extends BaseController {

	private PwdInquiryService service = new PwdInquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String lookupNo;
		try {
			lookupNo = service.submit(
					param(request, "id"),
					param(request, "name"),
					param(request, "email"),
					TextUtil.parseInt(request.getParameter("secQuestion"), 0),
					param(request, "secAnswer"),
					clientIp(request));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/pwdinquiry/form.jsp";
		}
		response.setHeader("Cache-Control", "no-store");
		request.setAttribute("lookupNo", lookupNo);
		return VIEW + "/pwdinquiry/submitResult.jsp";
	}
}
