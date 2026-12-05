package kr.ac.kopo.controller.pwdinquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryService;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryServiceImpl;
import kr.ac.kopo.pwdinquiry.vo.PwdInquiryVO;
import kr.ac.kopo.util.ServiceException;

/**
 * F-08 비밀번호 문의 답변 조회 (POST /pwdInquiry/lookup.do)
 * 개인정보가 주소창에 남지 않도록 POST 로 받는다.
 * 조회에 성공하면 이 세션 + 이 문의 에만 유효한 '보기 권한'(10분)을 준다.
 */
public class PwdInquiryLookupController extends BaseController {

	public static final String GRANT = "pwdViewGrant";
	private static final long GRANT_MILLIS = 10 * 60 * 1000L;

	private PwdInquiryService service = new PwdInquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setHeader("Cache-Control", "no-store");
		// 다른 문의를 조회하면 이전 보기 권한은 사라짐
		request.getSession().removeAttribute(GRANT);

		PwdInquiryVO inquiry;
		try {
			inquiry = service.lookup(param(request, "id"), param(request, "name"), param(request, "lookupNo"), clientIp(request));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/pwdinquiry/form.jsp";
		}

		if (inquiry == null) {
			request.setAttribute("errorMsg", PwdInquiryServiceImpl.LOOKUP_FAIL);
			return VIEW + "/pwdinquiry/form.jsp";
		}
		if (inquiry.isCanViewTemp()) {
			request.getSession().setAttribute(GRANT, new long[] { inquiry.getPinqNo(), System.currentTimeMillis() + GRANT_MILLIS });
		}
		inquiry.setTempPwdEnc(inquiry.isCanViewTemp() ? "" : null);   // 화면에는 암호문을 넘기지 않음
		request.setAttribute("inquiry", inquiry);
		return VIEW + "/pwdinquiry/lookupResult.jsp";
	}
}
