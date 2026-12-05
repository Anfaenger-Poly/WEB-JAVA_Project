package kr.ac.kopo.framework;

import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kr.ac.kopo.controller.Controller;
import kr.ac.kopo.framework.HandlerMapping.Access;
import kr.ac.kopo.framework.HandlerMapping.Mapping;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.util.PasswordUtil;
import kr.ac.kopo.util.ServiceException;

/**
 * 모든 *.do 요청의 입구 (수업 예제 DispatcherServlet 확장)
 *
 *  1. URI -> Controller 찾기 (HandlerMapping)
 *  2. 요청 방식(GET/POST) 확인
 *  3. POST 이면 CSRF 토큰 확인 (SYS-003)
 *  4. 로그인 세션이 아직 유효한지 DB 로 확인 (비밀번호 변경·탈퇴·임시 비밀번호 재발급 반영)
 *  5. 권한 확인 : 비로그인 / 회원 / 관리자, 임시 비밀번호 세션은 비밀번호 변경·로그아웃만 허용
 *  6. Controller 실행 후 forward 또는 redirect
 */
@WebServlet("*.do")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class DispatcherServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	/** 임시 비밀번호로 로그인한 세션이 쓸 수 있는 주소 (USER-002) */
	private static final Set<String> TEMP_ALLOWED = Set.of(
			"/member/changePasswordForm.do", "/member/changePassword.do", "/logout.do");

	private HandlerMapping mappings;
	private MemberService memberService;

	@Override
	public void init(ServletConfig config) throws ServletException {
		super.init(config);
		mappings = new HandlerMapping();
		memberService = new MemberServiceImpl();
	}

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String context = request.getContextPath();
		String uri = request.getRequestURI().substring(context.length());

		Mapping mapping = mappings.getMapping(uri);
		if (mapping == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		if (!mapping.method().equalsIgnoreCase(request.getMethod())) {
			response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
			return;
		}

		HttpSession session = request.getSession();
		String csrf = (String) session.getAttribute("csrfToken");
		if (csrf == null) {
			csrf = PasswordUtil.randomToken(32);
			session.setAttribute("csrfToken", csrf);
		}

		// 3. CSRF
		if ("POST".equals(mapping.method()) && !sameToken(csrf, request.getParameter("csrfToken"))) {
			request.setAttribute("errorMsg", "요청이 만료되었습니다. 화면을 새로 고친 뒤 다시 시도해 주세요.");
			forward(request, response, "/WEB-INF/jsp/common/error.jsp");
			return;
		}

		// 4. 세션 유효성
		LoginUser user = (LoginUser) session.getAttribute("loginUser");
		if (user != null && !memberService.isSessionValid(user)) {
			session.invalidate();
			session = request.getSession();
			session.setAttribute("csrfToken", PasswordUtil.randomToken(32));
			session.setAttribute("flashMsg", "로그인 정보가 바뀌어 다시 로그인해야 합니다.");
			user = null;
		}

		// 5. 권한
		if (mapping.access() != Access.PUBLIC && user == null) {
			response.sendRedirect(context + "/login.do");
			return;
		}
		if (user != null && user.isTempMode() && !TEMP_ALLOWED.contains(uri)) {
			response.sendRedirect(context + "/member/changePasswordForm.do");
			return;
		}
		if (mapping.access() == Access.ADMIN && !user.isAdmin()) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		// 6. 실행
		try {
			Controller control = mapping.controller();
			String callPage = control.handleRequest(request, response);

			if (callPage == null) {
				return;
			}
			if (callPage.startsWith("redirect:")) {
				response.sendRedirect(context + callPage.substring("redirect:".length()));
			} else {
				forward(request, response, callPage);
			}
		} catch (ServiceException e) {
			request.setAttribute("errorMsg", e.getMessage());
			forward(request, response, "/WEB-INF/jsp/common/error.jsp");
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException(e);
		}
	}

	private void forward(HttpServletRequest request, HttpServletResponse response, String page)
			throws ServletException, IOException {
		RequestDispatcher dispatcher = request.getRequestDispatcher(page);
		dispatcher.forward(request, response);
	}

	private boolean sameToken(String expected, String actual) {
		if (actual == null) {
			return false;
		}
		return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
	}
}
