package kr.ac.kopo.framework;

import java.util.HashMap;
import java.util.Map;

import kr.ac.kopo.controller.Controller;
import kr.ac.kopo.controller.ForwardController;
import kr.ac.kopo.controller.admin.AdminInquiryDetailController;
import kr.ac.kopo.controller.admin.AdminInquiryListController;
import kr.ac.kopo.controller.admin.AdminInquiryProcessController;
import kr.ac.kopo.controller.admin.AdminMemberDeleteController;
import kr.ac.kopo.controller.admin.AdminMemberDetailController;
import kr.ac.kopo.controller.admin.AdminMemberListController;
import kr.ac.kopo.controller.admin.AdminPwdInquiryDetailController;
import kr.ac.kopo.controller.admin.AdminPwdInquiryListController;
import kr.ac.kopo.controller.admin.AdminPwdInquiryProcessController;
import kr.ac.kopo.controller.admin.AdminWordDeleteController;
import kr.ac.kopo.controller.admin.AdminWordEditController;
import kr.ac.kopo.controller.admin.AdminWordEditFormController;
import kr.ac.kopo.controller.admin.AdminWordUploadController;
import kr.ac.kopo.controller.admin.AdminWordWriteController;
import kr.ac.kopo.controller.inquiry.InquiryCancelController;
import kr.ac.kopo.controller.inquiry.InquiryDetailController;
import kr.ac.kopo.controller.inquiry.InquiryListController;
import kr.ac.kopo.controller.inquiry.InquiryWriteController;
import kr.ac.kopo.controller.member.ChangePasswordController;
import kr.ac.kopo.controller.member.EditController;
import kr.ac.kopo.controller.member.EditFormController;
import kr.ac.kopo.controller.member.JoinController;
import kr.ac.kopo.controller.member.LoginProcessController;
import kr.ac.kopo.controller.member.LogoutController;
import kr.ac.kopo.controller.member.WithdrawController;
import kr.ac.kopo.controller.pwdinquiry.PwdInquiryLookupController;
import kr.ac.kopo.controller.pwdinquiry.PwdInquirySubmitController;
import kr.ac.kopo.controller.pwdinquiry.PwdInquiryViewController;
import kr.ac.kopo.controller.test.TestListController;
import kr.ac.kopo.controller.test.TestResultController;
import kr.ac.kopo.controller.test.TestSaveAnswerController;
import kr.ac.kopo.controller.test.TestSolveController;
import kr.ac.kopo.controller.test.TestStartController;
import kr.ac.kopo.controller.test.TestStartFormController;
import kr.ac.kopo.controller.test.TestSubmitController;
import kr.ac.kopo.controller.test.WrongListController;
import kr.ac.kopo.controller.word.WordDetailController;
import kr.ac.kopo.controller.word.WordListController;
import kr.ac.kopo.controller.wordbook.WordbookAddWordsController;
import kr.ac.kopo.controller.wordbook.WordbookCopyController;
import kr.ac.kopo.controller.wordbook.WordbookCreateController;
import kr.ac.kopo.controller.wordbook.WordbookDeleteController;
import kr.ac.kopo.controller.wordbook.WordbookDetailController;
import kr.ac.kopo.controller.wordbook.WordbookEditController;
import kr.ac.kopo.controller.wordbook.WordbookMyListController;
import kr.ac.kopo.controller.wordbook.WordbookPublicDetailController;
import kr.ac.kopo.controller.wordbook.WordbookPublicListController;
import kr.ac.kopo.controller.wordbook.WordbookRemoveWordsController;
import kr.ac.kopo.controller.wordbook.WordbookVisibilityController;

/**
 * URI -> Controller 연결표 (수업 예제 HandlerMapping 확장)
 *   - GET  : 화면 조회
 *   - POST : 상태를 바꾸는 요청 (CSRF 토큰 검사)
 *   - Access : PUBLIC(비로그인 가능) / MEMBER(로그인 필요) / ADMIN(관리자만)
 * 전체 목록은 프로젝트URI정보.txt 참고
 */
public class HandlerMapping {

	public enum Access { PUBLIC, MEMBER, ADMIN }

	public record Mapping(String method, Access access, Controller controller) { }

	private static final String V = "/WEB-INF/jsp";

	private Map<String, Mapping> mappings = new HashMap<>();

	public HandlerMapping() {
		// ---------------- 회원 (USER) ----------------
		get ("/login.do",                       Access.PUBLIC, new ForwardController(V + "/member/loginForm.jsp"));
		post("/loginProcess.do",                Access.PUBLIC, new LoginProcessController());
		post("/logout.do",                      Access.MEMBER, new LogoutController());
		get ("/member/joinForm.do",             Access.PUBLIC, new ForwardController(V + "/member/joinForm.jsp"));
		post("/member/join.do",                 Access.PUBLIC, new JoinController());
		get ("/member/editForm.do",             Access.MEMBER, new EditFormController());
		post("/member/edit.do",                 Access.MEMBER, new EditController());
		get ("/member/changePasswordForm.do",   Access.MEMBER, new ForwardController(V + "/member/changePasswordForm.jsp"));
		post("/member/changePassword.do",       Access.MEMBER, new ChangePasswordController());
		get ("/member/withdrawForm.do",         Access.MEMBER, new ForwardController(V + "/member/withdrawForm.jsp"));
		post("/member/withdraw.do",             Access.MEMBER, new WithdrawController());

		// ---------------- 비밀번호 문의 (로그인 불필요) ----------------
		get ("/pwdInquiry/form.do",             Access.PUBLIC, new ForwardController(V + "/pwdinquiry/form.jsp"));
		post("/pwdInquiry/submit.do",           Access.PUBLIC, new PwdInquirySubmitController());
		post("/pwdInquiry/lookup.do",           Access.PUBLIC, new PwdInquiryLookupController());
		post("/pwdInquiry/view.do",             Access.PUBLIC, new PwdInquiryViewController());

		// ---------------- 단어 (WORD) ----------------
		get ("/word/list.do",                   Access.MEMBER, new WordListController());
		get ("/word/detail.do",                 Access.MEMBER, new WordDetailController());

		// ---------------- 단어집 (BOOK) ----------------
		get ("/wordbook/myList.do",             Access.MEMBER, new WordbookMyListController());
		get ("/wordbook/createForm.do",         Access.MEMBER, new ForwardController(V + "/wordbook/createForm.jsp"));
		post("/wordbook/create.do",             Access.MEMBER, new WordbookCreateController());
		get ("/wordbook/detail.do",             Access.MEMBER, new WordbookDetailController("detail.jsp"));
		get ("/wordbook/editForm.do",           Access.MEMBER, new WordbookDetailController("editForm.jsp"));
		post("/wordbook/edit.do",               Access.MEMBER, new WordbookEditController());
		post("/wordbook/delete.do",             Access.MEMBER, new WordbookDeleteController());
		post("/wordbook/addWords.do",           Access.MEMBER, new WordbookAddWordsController());
		post("/wordbook/removeWords.do",        Access.MEMBER, new WordbookRemoveWordsController());
		post("/wordbook/visibility.do",         Access.MEMBER, new WordbookVisibilityController());
		get ("/wordbook/publicList.do",         Access.MEMBER, new WordbookPublicListController());
		get ("/wordbook/publicDetail.do",       Access.MEMBER, new WordbookPublicDetailController());
		post("/wordbook/copy.do",               Access.MEMBER, new WordbookCopyController());

		// ---------------- 단어시험 (TEST) ----------------
		get ("/test/startForm.do",              Access.MEMBER, new TestStartFormController());
		post("/test/start.do",                  Access.MEMBER, new TestStartController());
		get ("/test/solve.do",                  Access.MEMBER, new TestSolveController());
		post("/test/saveAnswer.do",             Access.MEMBER, new TestSaveAnswerController());
		post("/test/submit.do",                 Access.MEMBER, new TestSubmitController());
		get ("/test/result.do",                 Access.MEMBER, new TestResultController());
		get ("/test/list.do",                   Access.MEMBER, new TestListController());
		get ("/test/wrongList.do",              Access.MEMBER, new WrongListController());

		// ---------------- 단어 추가 문의 (INQ) ----------------
		get ("/inquiry/list.do",                Access.MEMBER, new InquiryListController());
		get ("/inquiry/writeForm.do",           Access.MEMBER, new ForwardController(V + "/inquiry/writeForm.jsp"));
		post("/inquiry/write.do",               Access.MEMBER, new InquiryWriteController());
		get ("/inquiry/detail.do",              Access.MEMBER, new InquiryDetailController());
		post("/inquiry/cancel.do",              Access.MEMBER, new InquiryCancelController());

		// ---------------- 관리자 (ADMIN) ----------------
		get ("/admin/member/list.do",           Access.ADMIN, new AdminMemberListController());
		get ("/admin/member/detail.do",         Access.ADMIN, new AdminMemberDetailController());
		post("/admin/member/delete.do",         Access.ADMIN, new AdminMemberDeleteController());
		get ("/admin/pwdInquiry/list.do",       Access.ADMIN, new AdminPwdInquiryListController());
		get ("/admin/pwdInquiry/detail.do",     Access.ADMIN, new AdminPwdInquiryDetailController());
		post("/admin/pwdInquiry/process.do",    Access.ADMIN, new AdminPwdInquiryProcessController());
		get ("/admin/word/writeForm.do",        Access.ADMIN, new ForwardController(V + "/admin/wordForm.jsp"));
		post("/admin/word/write.do",            Access.ADMIN, new AdminWordWriteController());
		get ("/admin/word/editForm.do",         Access.ADMIN, new AdminWordEditFormController());
		post("/admin/word/edit.do",             Access.ADMIN, new AdminWordEditController());
		post("/admin/word/delete.do",           Access.ADMIN, new AdminWordDeleteController());
		get ("/admin/word/uploadForm.do",       Access.ADMIN, new ForwardController(V + "/admin/wordUpload.jsp"));
		post("/admin/word/upload.do",           Access.ADMIN, new AdminWordUploadController());
		get ("/admin/inquiry/list.do",          Access.ADMIN, new AdminInquiryListController());
		get ("/admin/inquiry/detail.do",        Access.ADMIN, new AdminInquiryDetailController());
		post("/admin/inquiry/process.do",       Access.ADMIN, new AdminInquiryProcessController());
	}

	private void get(String uri, Access access, Controller controller) {
		mappings.put(uri, new Mapping("GET", access, controller));
	}

	private void post(String uri, Access access, Controller controller) {
		mappings.put(uri, new Mapping("POST", access, controller));
	}

	public Mapping getMapping(String uri) {
		return mappings.get(uri);
	}
}
