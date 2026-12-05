package kr.ac.kopo.word.service;

import java.util.ArrayList;
import java.util.List;

/** CSV 일괄 등록 결과 (ADMIN-008) */
public class CsvUploadResult {

	private int successCount;
	private final List<String> skipped = new ArrayList<>();

	public void addSkipped(int lineNo, String reason) {
		skipped.add(lineNo + "번째 줄 : " + reason);
	}

	public int getSuccessCount() { return successCount; }
	public void setSuccessCount(int successCount) { this.successCount = successCount; }
	public List<String> getSkipped() { return skipped; }
}
