package kr.ac.kopo.framework;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

/**
 * 모든 요청·응답을 UTF-8 로 처리 (DATA-002 : 한글, ä ö ü ß 깨짐 방지)
 * 파라미터를 읽기 전에 인코딩을 정해야 하므로 DispatcherServlet 보다 먼저 실행되는 필터에서 지정한다.
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		if (request.getCharacterEncoding() == null) {
			request.setCharacterEncoding("UTF-8");
		}
		response.setCharacterEncoding("UTF-8");
		chain.doFilter(request, response);
	}
}
