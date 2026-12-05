package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;
import kr.ac.kopo.test.vo.TestVO;

/** F-18 시험 풀이 화면 (GET /test/solve.do?testNo=) - 정답 정보는 내려보내지 않음 */
public class TestSolveController extends BaseController {

	private TestService testService = new TestServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberNo = loginUser(request).getMemberNo();
		long testNo = paramLong(request, "testNo");

		TestVO test = testService.getMyTest(memberNo, testNo);
		if ("SUBMITTED".equals(test.getStatus())) {
			return "redirect:/test/result.do?testNo=" + testNo;
		}
		request.setAttribute("test", test);
		request.setAttribute("questions", testService.getQuestionsForSolve(memberNo, testNo));
		return VIEW + "/test/solve.jsp";
	}
}
