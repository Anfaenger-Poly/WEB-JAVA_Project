package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;

/** F-19 / F-20 채점 결과·기록 상세 (GET /test/result.do?testNo=) */
public class TestResultController extends BaseController {

	private TestService testService = new TestServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberNo = loginUser(request).getMemberNo();
		long testNo = paramLong(request, "testNo");

		request.setAttribute("questions", testService.getResultQuestions(memberNo, testNo));
		request.setAttribute("test", testService.getMyTest(memberNo, testNo));
		return VIEW + "/test/result.jsp";
	}
}
