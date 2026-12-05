package kr.ac.kopo.controller.admin;

import java.io.InputStream;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import kr.ac.kopo.controller.BaseController;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.word.service.WordService;
import kr.ac.kopo.word.service.WordServiceImpl;

/**
 * F-32 단어 일괄 등록 (POST /admin/word/upload.do, multipart/form-data)
 * 파일 크기 상한(5MB)은 DispatcherServlet 의 @MultipartConfig 와 서비스에서 함께 확인
 */
public class AdminWordUploadController extends BaseController {

	private WordService service = new WordServiceImpl();

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Part part;
		try {
			part = request.getPart("csvFile");
		} catch (IllegalStateException e) {
			return uploadError(request, "파일 크기는 5MB 까지 허용됩니다.");
		}
		if (part == null || part.getSize() == 0) {
			return uploadError(request, "CSV 파일을 선택해 주세요.");
		}

		byte[] bytes;
		try (InputStream in = part.getInputStream()) {
			bytes = in.readAllBytes();
		}
		try {
			request.setAttribute("result", service.uploadCsv(bytes, loginUser(request).getId()));
		} catch (ServiceException e) {
			return uploadError(request, e.getMessage());
		}
		return VIEW + "/admin/wordUpload.jsp";
	}

	private String uploadError(HttpServletRequest request, String msg) {
		request.setAttribute("errorMsg", msg);
		return VIEW + "/admin/wordUpload.jsp";
	}
}
