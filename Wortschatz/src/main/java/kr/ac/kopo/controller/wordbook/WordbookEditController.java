package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-11 단어집 이름·설명 수정 (POST /wordbook/edit.do) */
public class WordbookEditController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo = paramLong(request, "bookNo");
		service.update(loginUser(request).getMemberNo(), bookNo, param(request, "name"), param(request, "description"));
		flash(request, "단어집 정보를 수정했습니다.");
		return "redirect:/wordbook/detail.do?bookNo=" + bookNo;
	}
}
