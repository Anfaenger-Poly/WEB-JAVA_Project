package kr.ac.kopo.util;

/**
 * 사용자에게 그대로 보여 줄 안내 메시지를 담는 업무 예외.
 * (예 : "이미 사용 중인 아이디입니다.")
 * Service 에서 던지면 트랜잭션은 rollback 되고, Controller 는 메시지를 화면에 표시한다.
 */
public class ServiceException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ServiceException(String message) {
		super(message);
	}
}
