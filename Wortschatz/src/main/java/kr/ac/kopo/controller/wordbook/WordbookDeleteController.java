package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-11 단어집 삭제 (POST /wordbook/delete.do) - 확인 창은 JSP 의 confirm() */
public class WordbookDeleteController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		service.delete(loginUser(request).getMemberNo(), paramLong(request, "bookNo"));
		flash(request, "단어집을 삭제했습니다.");
		return "redirect:/wordbook/myList.do";
	}
}
