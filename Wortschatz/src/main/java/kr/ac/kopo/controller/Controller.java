package kr.ac.kopo.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface Controller {

	/**
	 * @return 응답할 jsp 경로
	 *         "redirect:/경로.do" 로 시작하면 해당 주소로 리다이렉트
	 *         null 이면 컨트롤러가 직접 응답을 작성한 것으로 보고 아무것도 하지 않음
	 */
	String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception;

}
