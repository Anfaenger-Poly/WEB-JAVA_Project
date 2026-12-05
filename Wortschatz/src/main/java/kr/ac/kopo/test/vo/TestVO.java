package kr.ac.kopo.test.vo;

public class TestVO {

	private long testNo;
	private long memberNo;
	private Long bookNo;            // 단어집이 삭제되면 null
	private String bookName;        // 시험 시작 시점의 단어집 이름
	private String testType;        // NORMAL / WRONG
	private String status;          // IN_PROGRESS / SUBMITTED / ENDED
	private String endReason;       // EXPIRED / REPLACED / BOOK_DELETED
	private int questionCount;
	private Integer correctCnt;
	private String startAt;
	private String submitAt;
	private boolean overdue;        // 시작 후 2시간 경과 여부 (DB 시각 기준)

	public String getTestTypeName() {
		return "WRONG".equals(testType) ? "오답 다시 풀기" : "일반";
	}

	public String getStatusName() {
		return switch (status) {
			case "IN_PROGRESS" -> "진행 중";
			case "SUBMITTED" -> "제출 완료";
			default -> "종료";
		};
	}

	public String getEndReasonName() {
		if (endReason == null) {
			return "";
		}
		return switch (endReason) {
			case "EXPIRED" -> "만료";
			case "REPLACED" -> "교체";
			case "BOOK_DELETED" -> "단어집 삭제";
			default -> endReason;
		};
	}

	public long getTestNo() { return testNo; }
	public void setTestNo(long testNo) { this.testNo = testNo; }
	public long getMemberNo() { return memberNo; }
	public void setMemberNo(long memberNo) { this.memberNo = memberNo; }
	public Long getBookNo() { return bookNo; }
	public void setBookNo(Long bookNo) { this.bookNo = bookNo; }
	public String getBookName() { return bookName; }
	public void setBookName(String bookName) { this.bookName = bookName; }
	public String getTestType() { return testType; }
	public void setTestType(String testType) { this.testType = testType; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getEndReason() { return endReason; }
	public void setEndReason(String endReason) { this.endReason = endReason; }
	public int getQuestionCount() { return questionCount; }
	public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }
	public Integer getCorrectCnt() { return correctCnt; }
	public void setCorrectCnt(Integer correctCnt) { this.correctCnt = correctCnt; }
	public String getStartAt() { return startAt; }
	public void setStartAt(String startAt) { this.startAt = startAt; }
	public String getSubmitAt() { return submitAt; }
	public void setSubmitAt(String submitAt) { this.submitAt = submitAt; }
	public boolean isOverdue() { return overdue; }
	public void setOverdue(boolean overdue) { this.overdue = overdue; }
}
