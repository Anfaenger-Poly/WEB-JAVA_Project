package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;
import kr.ac.kopo.wordbook.vo.WordbookVO;

/**
 * F-11 단어집 상세 (GET /wordbook/detail.do?bookNo=)   -> /WEB-INF/jsp/wordbook/detail.jsp
 *      단어집 수정폼 (GET /wordbook/editForm.do?bookNo=) -> /WEB-INF/jsp/wordbook/editForm.jsp
 * 둘 다 "본인 단어집 조회" 라서 화면만 다르게 하여 같은 컨트롤러를 사용
 */
public class WordbookDetailController extends BaseController {

	private final String view;
	private WordbookService service = new WordbookServiceImpl();

	public WordbookDetailController(String jspName) {
		this.view = VIEW + "/wordbook/" + jspName;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo = paramLong(request, "bookNo");
		WordbookVO book = service.getMyBook(loginUser(request).getMemberNo(), bookNo);

		request.setAttribute("book", book);
		request.setAttribute("wordList", service.getBookWords(bookNo));
		return view;
	}
}
