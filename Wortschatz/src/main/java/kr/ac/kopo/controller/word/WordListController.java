package kr.ac.kopo.controller.word;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.word.service.WordService;
import kr.ac.kopo.word.service.WordServiceImpl;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-01 단어 목록 조회·검색 (GET /word/list.do?keyword=&pos=&page=) */
public class WordListController extends BaseController {

	private WordService wordService = new WordServiceImpl();
	private WordbookService wordbookService = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String keyword = param(request, "keyword");
		String pos = param(request, "pos");
		int page = TextUtil.parseInt(request.getParameter("page"), 1);

		request.setAttribute("wordPage", wordService.getWordList(keyword, pos, page));
		// '선택한 단어 담기' 에 쓸 내 단어집 목록
		request.setAttribute("myBooks", wordbookService.getMyBooks(loginUser(request).getMemberNo()));
		return VIEW + "/word/list.jsp";
	}
}
