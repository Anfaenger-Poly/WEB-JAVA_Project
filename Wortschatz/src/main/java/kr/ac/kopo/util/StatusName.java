package kr.ac.kopo.util;

/** 문의 처리 상태 코드 -> 화면 이름 */
public class StatusName {

	public static String of(String status) {
		if (status == null) {
			return "";
		}
		return switch (status) {
			case "RECEIVED" -> "접수";
			case "PROCESSING" -> "처리 중";
			case "DONE" -> "완료";
			case "REJECTED" -> "반려";
			default -> status;
		};
	}
}
