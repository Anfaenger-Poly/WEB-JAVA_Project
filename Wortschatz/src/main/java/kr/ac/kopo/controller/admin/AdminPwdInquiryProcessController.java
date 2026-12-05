package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryService;
import kr.ac.kopo.pwdinquiry.service.PwdInquiryServiceImpl;

/**
 * F-28 비밀번호 문의 처리 (POST /admin/pwdInquiry/process.do  pinqNo, action=start|issue|reject, reason)
 */
public class AdminPwdInquiryProcessController extends BaseController {

	private PwdInquiryService service = new PwdInquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long pinqNo = paramLong(request, "pinqNo");
		String adminId = loginUser(request).getId();

		switch (param(request, "action")) {
			case "start" -> {
				service.startProcessing(pinqNo, adminId);
				flash(request, "처리 중으로 변경했습니다.");
			}
			case "issue" -> {
				service.issueTempPassword(pinqNo, adminId);
				flash(request, "임시 비밀번호를 발급했습니다. (값은 회원만 문의 답변 화면에서 한 번 볼 수 있습니다)");
			}
			case "reject" -> {
				service.reject(pinqNo, adminId, param(request, "reason"));
				flash(request, "반려 처리했습니다.");
			}
			default -> {
				return error(request, "알 수 없는 요청입니다.");
			}
		}
		return "redirect:/admin/pwdInquiry/detail.do?pinqNo=" + pinqNo;
	}
}
