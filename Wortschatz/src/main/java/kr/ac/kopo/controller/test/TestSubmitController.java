package kr.ac.kopo.controller.test;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.test.service.TestService;
import kr.ac.kopo.test.service.TestServiceImpl;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;

/**
 * F-19 제출·채점 (POST /test/submit.do  testNo, q1=보기번호, q2=..., ...)
 * 같은 문항에 값이 둘 이상이면 거절. 문항 집합 일치 여부는 서비스에서 검증.
 */
public class TestSubmitController extends BaseController {

	private TestService testService = new TestServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long testNo = paramLong(request, "testNo");

		Map<Integer, Integer> answers = new HashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			if (!name.matches("q\\d{1,4}")) {
				continue;
			}
			String[] values = request.getParameterValues(name);
			if (values.length != 1) {
				throw new ServiceException("한 문항에는 하나의 답만 제출할 수 있습니다.");
			}
			answers.put(Integer.parseInt(name.substring(1)), TextUtil.parseInt(values[0], -1));
		}

		testService.submit(loginUser(request).getMemberNo(), testNo, answers);
		return "redirect:/test/result.do?testNo=" + testNo;
	}
}
