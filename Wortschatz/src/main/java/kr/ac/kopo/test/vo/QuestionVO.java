package kr.ac.kopo.test.vo;

import java.util.ArrayList;
import java.util.List;

public class QuestionVO {

	private long testNo;
	private int questionNo;
	private long wordNo;             // 출제 원본 단어 번호
	private String direction;        // DE_TO_KO (독일어 -> 뜻) / KO_TO_DE (뜻 -> 독일어)
	private String question;
	private List<String> choices = new ArrayList<>();   // 보기 4개 (1번부터)
	private int answerIdx;           // 정답 보기 번호 1~4 (제출 전에는 화면에 보내지 않음)
	private Integer selectedIdx;
	private String correct;          // Y / N

	public String getDirectionName() {
		return "DE_TO_KO".equals(direction) ? "뜻을 고르세요" : "독일어 단어를 고르세요";
	}

	public String getSelectedText() {
		return selectedIdx == null ? "(선택 안 함)" : choices.get(selectedIdx - 1);
	}

	public String getAnswerText() {
		return answerIdx >= 1 && answerIdx <= choices.size() ? choices.get(answerIdx - 1) : "";
	}

	public long getTestNo() { return testNo; }
	public void setTestNo(long testNo) { this.testNo = testNo; }
	public int getQuestionNo() { return questionNo; }
	public void setQuestionNo(int questionNo) { this.questionNo = questionNo; }
	public long getWordNo() { return wordNo; }
	public void setWordNo(long wordNo) { this.wordNo = wordNo; }
	public String getDirection() { return direction; }
	public void setDirection(String direction) { this.direction = direction; }
	public String getQuestion() { return question; }
	public void setQuestion(String question) { this.question = question; }
	public List<String> getChoices() { return choices; }
	public void setChoices(List<String> choices) { this.choices = choices; }
	public int getAnswerIdx() { return answerIdx; }
	public void setAnswerIdx(int answerIdx) { this.answerIdx = answerIdx; }
	public Integer getSelectedIdx() { return selectedIdx; }
	public void setSelectedIdx(Integer selectedIdx) { this.selectedIdx = selectedIdx; }
	public String getCorrect() { return correct; }
	public void setCorrect(String correct) { this.correct = correct; }
}
