package kr.ac.kopo.controller.wordbook;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/**
 * F-12 단어집에 단어 담기 (POST /wordbook/addWords.do)
 *   bookNo = 0 (새 단어집) 이면 고른 단어를 들고 단어집 만들기 화면으로 이동
 */
public class WordbookAddWordsController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo = paramLong(request, "bookNo");
		String[] wordNos = request.getParameterValues("wordNo");

		if (bookNo <= 0) {
			StringBuilder url = new StringBuilder("redirect:/wordbook/createForm.do?x=1");
			for (Long no : TextUtil.parseLongs(wordNos)) {
				url.append("&wordNo=").append(URLEncoder.encode(String.valueOf(no), StandardCharsets.UTF_8));
			}
			return url.toString();
		}

		String msg = service.addWords(loginUser(request).getMemberNo(), bookNo, wordNos);
		flash(request, msg);
		return "redirect:/wordbook/detail.do?bookNo=" + bookNo;
	}
}
