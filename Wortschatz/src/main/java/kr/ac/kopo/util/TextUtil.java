package kr.ac.kopo.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 문자열 정규화 / 검증 공통 규칙
 */
public class TextUtil {

	/** 품사 목록 (ADMIN-005) */
	public static final List<String> POS_LIST = List.of("명사", "동사", "형용사", "부사", "기타");
	public static final String POS_NONE = "미지정";

	private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
	private static final Pattern USER_ID = Pattern.compile("^[A-Za-z0-9_]{4,20}$");

	public static boolean isBlank(String s) {
		return s == null || s.trim().isEmpty();
	}

	public static String trim(String s) {
		return s == null ? null : s.trim();
	}

	/** 비어 있으면 null, 아니면 trim */
	public static String trimToNull(String s) {
		return isBlank(s) ? null : s.trim();
	}

	public static String nfc(String s) {
		return s == null ? null : Normalizer.normalize(s, Normalizer.Form.NFC);
	}

	/** 단어 표기 정규화 : 앞뒤 공백 제거 + NFC (대소문자는 구분) */
	public static String normalizeWord(String word) {
		return word == null ? null : nfc(word.trim());
	}

	/** 품사 : 목록에 없거나 비어 있으면 '미지정' */
	public static String normalizePos(String pos) {
		if (pos == null) {
			return POS_NONE;
		}
		String p = pos.trim();
		return POS_LIST.contains(p) ? p : POS_NONE;
	}

	/** 품사 값이 허용 목록(빈 값 포함)인지 */
	public static boolean isValidPosInput(String pos) {
		return isBlank(pos) || POS_LIST.contains(pos.trim()) || POS_NONE.equals(pos.trim());
	}

	/**
	 * 뜻 검증·정규화 (ADMIN-005)
	 *   쉼표로 나눈 뒤 각 항목 trim, 빈 항목이 하나라도 있으면 null(거절)
	 *   정상이면 "뜻1, 뜻2" 형태로 다시 합쳐 반환
	 */
	public static String normalizeMeaning(String meaning) {
		if (isBlank(meaning)) {
			return null;
		}
		String[] parts = nfc(meaning).split(",", -1);
		List<String> list = new ArrayList<>();
		for (String p : parts) {
			String t = p.trim();
			if (t.isEmpty()) {
				return null;
			}
			list.add(t);
		}
		return String.join(", ", list);
	}

	/** 시험 보기 비교용 뜻 집합 (TEST-002) */
	public static Set<String> meaningSet(String meaning) {
		Set<String> set = new LinkedHashSet<>();
		if (meaning == null) {
			return set;
		}
		for (String p : meaning.split(",")) {
			String t = p.trim();
			if (!t.isEmpty()) {
				set.add(t);
			}
		}
		return set;
	}

	public static boolean isEmail(String email) {
		return email != null && email.length() <= 100 && EMAIL.matcher(email).matches();
	}

	public static boolean isValidUserId(String id) {
		return id != null && USER_ID.matcher(id).matches();
	}

	/** 잠금 카운터 키 : 계정 조회와 같은 비교 규칙(trim) */
	public static String idKey(String id) {
		String t = id == null ? "" : id.trim();
		return t.length() > 30 ? t.substring(0, 30) : t;
	}

	public static int parseInt(String s, int defaultValue) {
		try {
			return Integer.parseInt(s.trim());
		} catch (Exception e) {
			return defaultValue;
		}
	}

	public static long parseLong(String s, long defaultValue) {
		try {
			return Long.parseLong(s.trim());
		} catch (Exception e) {
			return defaultValue;
		}
	}

	/** 체크박스 등 여러 값 -> 번호 목록 (중복 제거) */
	public static List<Long> parseLongs(String[] values) {
		Set<Long> set = new LinkedHashSet<>();
		if (values != null) {
			for (String v : values) {
				long n = parseLong(v, -1);
				if (n > 0) {
					set.add(n);
				}
			}
		}
		return new ArrayList<>(set);
	}

	public static String limit(String s, int max) {
		if (s == null) {
			return null;
		}
		return s.length() > max ? s.substring(0, max) : s;
	}
}
