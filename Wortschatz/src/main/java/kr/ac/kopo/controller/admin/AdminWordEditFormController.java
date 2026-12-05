package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.word.service.WordService;
import kr.ac.kopo.word.service.WordServiceImpl;

/** F-30 단어 수정폼 (GET /admin/word/editForm.do?wordNo=) */
public class AdminWordEditFormController extends BaseController {

	private WordService service = new WordServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("word", service.getWord(paramLong(request, "wordNo")));
		return VIEW + "/admin/wordForm.jsp";
	}
}
