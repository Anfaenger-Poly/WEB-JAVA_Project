package kr.ac.kopo.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 표시용 임시 비밀번호 암호화 (DATA-007 : DB 와 분리하여 관리하는 키로 암호화)
 *
 * 키는 DB 가 아니라 환경 변수 WORTSCHATZ_KEY (Base64 로 인코딩한 32바이트) 에서 읽는다.
 *   예) PowerShell : [Convert]::ToBase64String((1..32 | % { Get-Random -Max 256 }))
 * 환경 변수가 없으면 서버 시작 때 임시 키를 만든다. 이 경우 서버를 재시작하면
 * 이전에 발급한 표시용 값은 복호화할 수 없으므로, 회원이 비밀번호 문의를 다시 접수하면 된다.
 */
public class CryptoUtil {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final SecretKey KEY = loadKey();

	private static SecretKey loadKey() {
		String env = System.getenv("WORTSCHATZ_KEY");
		byte[] raw;
		if (env != null && !env.isBlank()) {
			raw = Base64.getDecoder().decode(env.trim());
		} else {
			System.out.println("[Wortschatz] WORTSCHATZ_KEY 환경 변수가 없어 임시 암호화 키를 사용합니다.");
			raw = new byte[32];
			RANDOM.nextBytes(raw);
		}
		return new SecretKeySpec(raw, "AES");
	}

	public static String encrypt(String plain) {
		try {
			byte[] iv = new byte[12];
			RANDOM.nextBytes(iv);
			Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
			c.init(Cipher.ENCRYPT_MODE, KEY, new GCMParameterSpec(128, iv));
			byte[] enc = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
			ByteBuffer buf = ByteBuffer.allocate(iv.length + enc.length).put(iv).put(enc);
			return Base64.getEncoder().encodeToString(buf.array());
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	/** 복호화할 수 없으면(키가 바뀐 경우 등) null */
	public static String decrypt(String encoded) {
		try {
			byte[] all = Base64.getDecoder().decode(encoded);
			Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
			c.init(Cipher.DECRYPT_MODE, KEY, new GCMParameterSpec(128, all, 0, 12));
			byte[] dec = c.doFinal(all, 12, all.length - 12);
			return new String(dec, StandardCharsets.UTF_8);
		} catch (Exception e) {
			return null;
		}
	}
}
