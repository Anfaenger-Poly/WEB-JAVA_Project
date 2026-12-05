package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-15 공개 단어집 열람 (GET /wordbook/publicDetail.do?bookNo=) - 수정 불가, 복사만 가능 */
public class WordbookPublicDetailController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo = paramLong(request, "bookNo");
		request.setAttribute("book", service.getPublicBook(bookNo));
		request.setAttribute("wordList", service.getBookWords(bookNo));
		return VIEW + "/wordbook/publicDetail.jsp";
	}
}
