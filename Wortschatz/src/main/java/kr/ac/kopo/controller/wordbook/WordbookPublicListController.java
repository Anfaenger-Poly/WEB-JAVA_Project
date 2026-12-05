package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-15 공개 단어집 목록·검색 (GET /wordbook/publicList.do?keyword=) */
public class WordbookPublicListController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("bookList", service.getPublicBooks(param(request, "keyword"), loginUser(request).getMemberNo()));
		return VIEW + "/wordbook/publicList.jsp";
	}
}
