package kr.ac.kopo.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * 비밀번호 / 보안 질문의 답 해시 (DATA-001 : 복원할 수 없는 해시 + 솔트)
 *   저장 형식 : 반복횟수:솔트(Base64):해시(Base64)
 */
public class PasswordUtil {

	private static final int ITERATIONS = 120_000;
	private static final int KEY_BITS = 256;
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final String ALNUM = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

	public static String hash(String plain) {
		byte[] salt = new byte[16];
		RANDOM.nextBytes(salt);
		byte[] h = pbkdf2(plain, salt, ITERATIONS);
		return ITERATIONS + ":" + b64(salt) + ":" + b64(h);
	}

	public static boolean matches(String plain, String stored) {
		if (plain == null || stored == null) {
			return false;
		}
		String[] parts = stored.split(":");
		if (parts.length != 3) {
			return false;
		}
		int it = Integer.parseInt(parts[0]);
		byte[] salt = Base64.getDecoder().decode(parts[1]);
		byte[] expected = Base64.getDecoder().decode(parts[2]);
		byte[] actual = pbkdf2(plain, salt, it);
		return MessageDigest.isEqual(expected, actual);
	}

	/** 보안 질문의 답 정규화 : 앞뒤 공백 제거 + 대소문자 무시 */
	public static String normalizeAnswer(String answer) {
		return answer == null ? "" : TextUtil.nfc(answer.trim()).toLowerCase();
	}

	/** 조회용 문의번호처럼 추측하기 어려운 값을 SHA-256 으로 저장할 때 사용 */
	public static String sha256(String value) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			return b64(md.digest(value.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	/** 영문+숫자 무작위 문자열 (헷갈리는 0/O, 1/l/I 제외) */
	public static String randomToken(int length) {
		StringBuilder sb = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			sb.append(ALNUM.charAt(RANDOM.nextInt(ALNUM.length())));
		}
		return sb.toString();
	}

	private static byte[] pbkdf2(String plain, byte[] salt, int iterations) {
		try {
			PBEKeySpec spec = new PBEKeySpec(plain.toCharArray(), salt, iterations, KEY_BITS);
			SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			return f.generateSecret(spec).getEncoded();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static String b64(byte[] b) {
		return Base64.getEncoder().encodeToString(b);
	}
}
