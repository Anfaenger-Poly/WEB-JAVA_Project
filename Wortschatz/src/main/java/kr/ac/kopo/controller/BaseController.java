package kr.ac.kopo.controller;

import jakarta.servlet.http.HttpServletRequest;
import kr.ac.kopo.member.vo.LoginUser;

/**
 * 여러 컨트롤러에서 반복되는 작은 기능 모음
 */
public abstract class BaseController implements Controller {

	/** JSP 경로 앞부분 (JSP 는 직접 주소로 열리지 않도록 WEB-INF 아래에 둠) */
	protected static final String VIEW = "/WEB-INF/jsp";

	protected LoginUser loginUser(HttpServletRequest request) {
		return (LoginUser) request.getSession().getAttribute("loginUser");
	}

	/** 리다이렉트 후 다음 화면 상단에 한 번 보여 줄 메시지 */
	protected void flash(HttpServletRequest request, String msg) {
		request.getSession().setAttribute("flashMsg", msg);
	}

	/** 오류 메시지를 보여 주고 이전 화면으로 돌아가는 공통 오류 화면 */
	protected String error(HttpServletRequest request, String msg) {
		request.setAttribute("errorMsg", msg);
		return VIEW + "/common/error.jsp";
	}

	protected long paramLong(HttpServletRequest request, String name) {
		try {
			return Long.parseLong(request.getParameter(name).trim());
		} catch (Exception e) {
			return -1;
		}
	}

	protected String param(HttpServletRequest request, String name) {
		String v = request.getParameter(name);
		return v == null ? "" : v;
	}

	protected String clientIp(HttpServletRequest request) {
		return request.getRemoteAddr();
	}
}
