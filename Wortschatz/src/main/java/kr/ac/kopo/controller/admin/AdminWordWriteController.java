package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.word.service.WordService;
import kr.ac.kopo.word.service.WordServiceImpl;
import kr.ac.kopo.word.vo.WordVO;

/** F-29 단어 등록 (POST /admin/word/write.do) */
public class AdminWordWriteController extends BaseController {

	private WordService service = new WordServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WordVO word = new WordVO(param(request, "word"), param(request, "pos"), param(request, "meaning"),
				param(request, "grammar"), param(request, "example"));
		long wordNo;
		try {
			wordNo = service.addWord(word, loginUser(request).getId());
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/admin/wordForm.jsp";
		}
		flash(request, "단어를 등록했습니다.");
		return "redirect:/word/detail.do?wordNo=" + wordNo;
	}
}
