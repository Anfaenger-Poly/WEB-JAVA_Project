package kr.ac.kopo.controller.test;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-21 오답 목록 (GET /test/wrongList.do?bookNo=) */
public class WrongListController extends BaseController {

	private TestService testService = new TestServiceImpl();
	private WordbookService wordbookService = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		LoginUser user = loginUser(request);
		long bookNo = paramLong(request, "bookNo");
		request.setAttribute("book", wordbookService.getMyBook(user.getMemberNo(), bookNo));
		request.setAttribute("wrongList", testService.getWrongWords(user.getMemberNo(), bookNo));
		return VIEW + "/test/wrongList.jsp";
	}
}
