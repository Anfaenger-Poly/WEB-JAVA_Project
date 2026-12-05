package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-16 공개 단어집 복사 (POST /wordbook/copy.do  bookNo, name) */
public class WordbookCopyController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long newBookNo = service.copy(loginUser(request).getMemberNo(), paramLong(request, "bookNo"), param(request, "name"));
		flash(request, "내 단어집으로 복사했습니다.");
		return "redirect:/wordbook/detail.do?bookNo=" + newBookNo;
	}
}
