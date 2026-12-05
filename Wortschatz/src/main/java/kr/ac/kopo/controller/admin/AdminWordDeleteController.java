package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.word.service.WordService;
import kr.ac.kopo.word.service.WordServiceImpl;

/** F-31 단어 삭제 (POST /admin/word/delete.do) - 확인 창(영향받는 단어집 수 표시)은 상세 JSP */
public class AdminWordDeleteController extends BaseController {

	private WordService service = new WordServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		service.deleteWord(paramLong(request, "wordNo"), loginUser(request).getId());
		flash(request, "단어를 삭제했습니다.");
		return "redirect:/word/list.do";
	}
}
