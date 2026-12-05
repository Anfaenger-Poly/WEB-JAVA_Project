package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;
import kr.ac.kopo.util.TextUtil;

/**
 * F-18 풀이 중 선택값 임시 저장 (POST /test/saveAnswer.do, 화면의 fetch 로 호출)
 * JSP 대신 "OK" / "FAIL" 글자만 응답하므로 null 을 반환
 */
public class TestSaveAnswerController extends BaseController {

	private TestService testService = new TestServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		boolean ok = testService.saveAnswer(loginUser(request).getMemberNo(),
				paramLong(request, "testNo"),
				TextUtil.parseInt(request.getParameter("questionNo"), -1),
				TextUtil.parseInt(request.getParameter("selected"), -1));

		response.setContentType("text/plain; charset=UTF-8");
		if (!ok) {
			response.setStatus(HttpServletResponse.SC_CONFLICT);
		}
		response.getWriter().write(ok ? "OK" : "FAIL");
		return null;
	}
}
