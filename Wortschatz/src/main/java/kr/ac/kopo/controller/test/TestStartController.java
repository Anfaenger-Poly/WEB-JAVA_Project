package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.test.service.StartResult;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/**
 * F-17 / F-21 시험 시작 (POST /test/start.do  bookNo, type, count, confirmedCount)
 * 요청보다 적게 출제되면 줄어든 수를 안내하고, 회원이 확인한 뒤에만 시작
 */
public class TestStartController extends BaseController {

	private TestService testService = new TestServiceImpl();
	private WordbookService wordbookService = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberNo = loginUser(request).getMemberNo();
		long bookNo = paramLong(request, "bookNo");
		String type = "WRONG".equals(request.getParameter("type")) ? "WRONG" : "NORMAL";

		String rawCount = param(request, "count").trim();
		if (!rawCount.matches("\\d{1,4}")) {
			throw new ServiceException("문항 수는 1 이상의 정수로 입력해 주세요.");
		}
		int count = Integer.parseInt(rawCount);
		int confirmed = TextUtil.parseInt(request.getParameter("confirmedCount"), 0);

		StartResult result = testService.start(memberNo, bookNo, type, count, confirmed);
		if (!result.isStarted()) {
			request.setAttribute("book", wordbookService.getMyBook(memberNo, bookNo));
			request.setAttribute("type", type);
			request.setAttribute("count", count);
			request.setAttribute("reducedCount", result.getNeedConfirmCount());
			return VIEW + "/test/startConfirm.jsp";
		}
		return "redirect:/test/solve.do?testNo=" + result.getTestNo();
	}
}
