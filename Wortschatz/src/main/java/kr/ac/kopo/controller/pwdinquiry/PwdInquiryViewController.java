package kr.ac.kopo.controller.pwdinquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryService;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryServiceImpl;

/**
 * F-08 임시 비밀번호 보기 (POST /pwdInquiry/view.do, CSRF 보호, 캐시 금지)
 * 보기 권한(세션·문의 번호, 10분)을 확인한 뒤 단 한 번만 보여 준다.
 */
public class PwdInquiryViewController extends BaseController {

	private PwdInquiryService service = new PwdInquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		response.setHeader("Cache-Control", "no-store");
		response.setHeader("Pragma", "no-cache");

		HttpSession session = request.getSession();
		long[] grant = (long[]) session.getAttribute(PwdInquiryLookupController.GRANT);
		session.removeAttribute(PwdInquiryLookupController.GRANT);

		long pinqNo = paramLong(request, "pinqNo");
		String temp = null;
		if (grant != null && grant[0] == pinqNo && grant[1] > System.currentTimeMillis()) {
			temp = service.revealTemp(pinqNo);
		}
		if (temp == null) {
			return error(request, "임시 비밀번호를 볼 수 없습니다. (이미 확인했거나, 만료·폐기되었거나, 보기 권한이 만료됨) "
					+ "답변을 다시 조회해 한 번 더 시도해 주세요. 그래도 볼 수 없으면 비밀번호 문의를 다시 접수해 주세요.");
		}
		request.setAttribute("tempPassword", temp);
		return VIEW + "/pwdinquiry/view.jsp";
	}
}
