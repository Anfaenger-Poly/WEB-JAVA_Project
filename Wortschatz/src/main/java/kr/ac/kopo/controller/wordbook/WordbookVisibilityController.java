package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-14 단어집 공개 설정 (POST /wordbook/visibility.do  isPublic=Y|N) */
public class WordbookVisibilityController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo = paramLong(request, "bookNo");
		boolean makePublic = "Y".equals(request.getParameter("isPublic"));
		service.setVisibility(loginUser(request).getMemberNo(), bookNo, makePublic);
		flash(request, makePublic ? "단어집을 공개했습니다." : "단어집을 비공개로 바꿨습니다.");
		return "redirect:/wordbook/detail.do?bookNo=" + bookNo;
	}
}
