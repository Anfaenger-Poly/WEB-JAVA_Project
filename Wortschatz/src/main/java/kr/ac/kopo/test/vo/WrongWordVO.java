package kr.ac.kopo.test.vo;

public class WrongWordVO {

	private long bookNo;
	private long wordNo;
	private String word;
	private String pos;
	private String meaning;
	private int wrongCnt;
	private String lastWrongAt;

	public long getBookNo() { return bookNo; }
	public void setBookNo(long bookNo) { this.bookNo = bookNo; }
	public long getWordNo() { return wordNo; }
	public void setWordNo(long wordNo) { this.wordNo = wordNo; }
	public String getWord() { return word; }
	public void setWord(String word) { this.word = word; }
	public String getPos() { return pos; }
	public void setPos(String pos) { this.pos = pos; }
	public String getMeaning() { return meaning; }
	public void setMeaning(String meaning) { this.meaning = meaning; }
	public int getWrongCnt() { return wrongCnt; }
	public void setWrongCnt(int wrongCnt) { this.wrongCnt = wrongCnt; }
	public String getLastWrongAt() { return lastWrongAt; }
	public void setLastWrongAt(String lastWrongAt) { this.lastWrongAt = lastWrongAt; }
}
