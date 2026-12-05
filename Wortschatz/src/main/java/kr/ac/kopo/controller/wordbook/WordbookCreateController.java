package kr.ac.kopo.controller.wordbook;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.wordbook.service.WordbookService;
import kr.ac.kopo.wordbook.service.WordbookServiceImpl;

/** F-09 단어집 만들기 (POST /wordbook/create.do) - wordNo 가 함께 오면 바로 담음 */
public class WordbookCreateController extends BaseController {

	private WordbookService service = new WordbookServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long bookNo;
		try {
			bookNo = service.create(loginUser(request).getMemberNo(),
					param(request, "name"),
					param(request, "description"),
					TextUtil.parseLongs(request.getParameterValues("wordNo")));
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			return VIEW + "/wordbook/createForm.jsp";
		}
		flash(request, "단어집을 만들었습니다.");
		return "redirect:/wordbook/detail.do?bookNo=" + bookNo;
	}
}
