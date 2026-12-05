package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-13 단어집에서 단어 빼기 (POST /wordbook/removeWords.do) */
public class WordbookRemoveWordsController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo = paramLong(request, "bookNo");
		String msg = service.removeWords(loginUser(request).getMemberNo(), bookNo,
				TextUtil.parseLongs(request.getParameterValues("wordNo")));
		flash(request, msg);
		return "redirect:/wordbook/detail.do?bookNo=" + bookNo;
	}
}
