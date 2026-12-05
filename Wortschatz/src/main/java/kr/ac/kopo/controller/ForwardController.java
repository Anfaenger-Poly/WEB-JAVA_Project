package kr.ac.kopo.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 하는 일 없이 JSP 만 보여 주는 화면(입력폼 등)용 공통 컨트롤러.
 * (수업 예제의 BoardWriteFormController, LoginController 와 같은 역할)
 */
public class ForwardController implements Controller {

	private final String view;

	public ForwardController(String view) {
		this.view = view;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		return view;
	}
}
