package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-10 내 단어집 목록 (GET /wordbook/myList.do) - 로그인 후 첫 화면 */
public class WordbookMyListController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("bookList", service.getMyBooks(loginUser(request).getMemberNo()));
		return VIEW + "/wordbook/myList.jsp";
	}
}
