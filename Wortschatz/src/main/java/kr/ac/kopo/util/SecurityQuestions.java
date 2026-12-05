package kr.ac.kopo.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 시스템이 정한 보안 질문 목록 (USER-001)
 */
public class SecurityQuestions {

	private static final Map<Integer, String> QUESTIONS = new LinkedHashMap<>();

	static {
		QUESTIONS.put(1, "처음 다닌 초등학교 이름은?");
		QUESTIONS.put(2, "어릴 때 가장 친했던 친구 이름은?");
		QUESTIONS.put(3, "처음 키운 반려동물 이름은?");
		QUESTIONS.put(4, "어머니의 고향은?");
		QUESTIONS.put(5, "가장 기억에 남는 선생님 성함은?");
	}

	public static Map<Integer, String> getAll() {
		return QUESTIONS;
	}

	public static boolean isValid(int no) {
		return QUESTIONS.containsKey(no);
	}
}
