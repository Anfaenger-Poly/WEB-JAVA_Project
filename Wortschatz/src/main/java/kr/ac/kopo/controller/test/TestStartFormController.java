package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/**
 * F-17 / F-21 시험 시작 화면 (GET /test/startForm.do?bookNo=&type=NORMAL|WRONG)
 * 출제 가능한 문항 수가 10 보다 적으면 기본값을 그 수로 줄여 보여 줌
 */
public class TestStartFormController extends BaseController {

	private TestService testService = new TestServiceImpl();
	private WordbookService wordbookService = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		LoginUser user = loginUser(request);
		long bookNo = paramLong(request, "bookNo");
		String type = "WRONG".equals(request.getParameter("type")) ? "WRONG" : "NORMAL";

		request.setAttribute("book", wordbookService.getMyBook(user.getMemberNo(), bookNo));
		int available = testService.countAvailable(user.getMemberNo(), bookNo, type);
		request.setAttribute("type", type);
		request.setAttribute("available", available);
		request.setAttribute("defaultCount", Math.min(TestServiceImpl.DEFAULT_COUNT, available));
		return VIEW + "/test/startForm.jsp";
	}
}
