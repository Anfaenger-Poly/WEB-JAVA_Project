package kr.ac.kopo.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.inquiry.service.InquiryService;
import kr.ac.kopo.inquiry.service.InquiryServiceImpl;
import kr.ac.kopo.word.vo.WordVO;

/**
 * F-33 단어 추가 문의 처리 (POST /admin/inquiry/process.do)
 *   action = start    : 접수 -> 처리 중
 *   action = link     : 기존 단어 번호(wordNo)에 연결하여 완료
 *   action = register : 새 단어를 등록하고 완료 (등록 실패 시 완료도 취소)
 *   action = reject   : 사유(answer)를 적어 반려
 */
public class AdminInquiryProcessController extends BaseController {

	private InquiryService service = new InquiryServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long inqNo = paramLong(request, "inqNo");
		String adminId = loginUser(request).getId();
		String answer = param(request, "answer");

		switch (param(request, "action")) {
			case "start" -> service.startProcessing(inqNo, adminId);
			case "link" -> service.complete(inqNo, adminId, answer, paramLong(request, "wordNo"), null);
			case "register" -> {
				WordVO word = new WordVO(param(request, "word"), param(request, "pos"), param(request, "meaning"),
						param(request, "grammar"), param(request, "example"));
				service.complete(inqNo, adminId, answer, 0, word);
			}
			case "reject" -> service.reject(inqNo, adminId, answer);
			default -> {
				return error(request, "알 수 없는 요청입니다.");
			}
		}
		flash(request, "문의 상태를 변경했습니다.");
		return "redirect:/admin/inquiry/detail.do?inqNo=" + inqNo;
	}
}
