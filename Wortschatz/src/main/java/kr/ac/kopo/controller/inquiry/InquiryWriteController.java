package kr.ac.kopo.controller.inquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;
import kr.ac.kopo.util.ServiceException;

/** F-22 단어 추가 문의 등록 (POST /inquiry/write.do) */
public class InquiryWriteController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		try {
			service.register(loginUser(request).getMemberNo(),
					param(request, "word"), param(request, "pos"), param(request, "meaning"), param(request, "reason"));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/inquiry/writeForm.jsp";
		}
		flash(request, "문의를 접수했습니다.");
		return "redirect:/inquiry/list.do";
	}
}
