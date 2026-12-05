package kr.ac.kopo.controller.word;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.word.service.WordService;
import kr.ac.kopo.word.service.WordServiceImpl;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-02 단어 상세 조회 (GET /word/detail.do?wordNo=) */
public class WordDetailController extends BaseController {

	private WordService wordService = new WordServiceImpl();
	private WordbookService wordbookService = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		LoginUser user = loginUser(request);
		long wordNo = paramLong(request, "wordNo");

		request.setAttribute("word", wordService.getWord(wordNo));
		request.setAttribute("myBooks", wordbookService.getMyBooks(user.getMemberNo()));
		if (user.isAdmin()) {
			// 삭제 확인 창에 보여 줄 '이 단어가 담긴 단어집 수' (ADMIN-007)
			request.setAttribute("bookCount", wordService.countBooksContaining(wordNo));
		}
		return VIEW + "/word/detail.jsp";
	}
}
