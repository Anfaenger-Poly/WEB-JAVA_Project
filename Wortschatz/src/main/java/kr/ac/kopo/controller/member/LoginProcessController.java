package kr.ac.kopo.controller.member;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.member.service.LoginResult;
import kr.ac.kopo.member.service.MemberService;
import kr.ac.kopo.member.service.MemberServiceImpl;
import kr.ac.kopo.member.vo.LoginUser;

/**
 * F-04 로그인 (POST /loginProcess.do)
 *
 *  1. 사용자가 입력한 id, password 추출
 *  2. DB 에서 회원 확인 (잠금 확인, 해시 비교, 임시 비밀번호 확인)
 *  3-1. 실패하면 로그인폼으로 응답
 *  3-2. 성공하면 세션 ID 를 새로 발급하고 세션에 사용자 등록 후 내 단어집 목록으로
 *       (임시 비밀번호이면 비밀번호 변경 화면으로)
 */
public class LoginProcessController extends BaseController {

	private MemberService memberService = new MemberServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String id = param(request, "id");
		String password = param(request, "password");

		LoginResult result = memberService.login(id, password, clientIp(request));
		if (!result.isSuccess()) {
			request.setAttribute("errorMsg", result.getError());
			return VIEW + "/member/loginForm.jsp";
		}

		LoginUser user = result.getUser();
		request.changeSessionId();                       // 세션 고정 공격 방지
		request.getSession().setAttribute("loginUser", user);

		if (user.isTempMode()) {
			flash(request, "임시 비밀번호로 로그인했습니다. 새 비밀번호를 설정해야 다른 기능을 이용할 수 있습니다.");
			return "redirect:/member/changePasswordForm.do";
		}
		if (user.isNeedSecQuestion()) {
			flash(request, "보안 질문이 등록되어 있지 않습니다. 내 정보 수정에서 보안 질문을 등록해 주세요. (비밀번호 문의 때 필요)");
		}
		return "redirect:/wordbook/myList.do";
	}
}
