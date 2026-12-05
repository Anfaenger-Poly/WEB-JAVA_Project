package kr.ac.kopo.test.service;

/**
 * 시험 시작 결과
 *   - testNo > 0         : 시작됨
 *   - needConfirmCount>0 : 요청보다 적은 문항만 만들 수 있어 회원 확인이 필요 (TEST-001)
 */
public class StartResult {

	private final long testNo;
	private final int needConfirmCount;

	private StartResult(long testNo, int needConfirmCount) {
		this.testNo = testNo;
		this.needConfirmCount = needConfirmCount;
	}

	public static StartResult started(long testNo) {
		return new StartResult(testNo, 0);
	}

	public static StartResult needConfirm(int count) {
		return new StartResult(0, count);
	}

	public boolean isStarted() {
		return testNo > 0;
	}

	public long getTestNo() {
		return testNo;
	}

	public int getNeedConfirmCount() {
		return needConfirmCount;
	}
}
