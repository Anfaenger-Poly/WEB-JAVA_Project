package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;

/** F-20 시험 기록 목록 (GET /test/list.do) */
public class TestListController extends BaseController {

	private TestService testService = new TestServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("testList", testService.getHistory(loginUser(request).getMemberNo()));
		return VIEW + "/test/list.jsp";
	}
}
