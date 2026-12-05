package kr.ac.kopo.word.vo;

public class WordVO {

	private long wordNo;
	private String word;
	private String pos;
	private String meaning;
	private String grammar;
	private String example;
	private String regDate;

	public WordVO() {
	}

	public WordVO(String word, String pos, String meaning, String grammar, String example) {
		this.word = word;
		this.pos = pos;
		this.meaning = meaning;
		this.grammar = grammar;
		this.example = example;
	}

	public long getWordNo() { return wordNo; }
	public void setWordNo(long wordNo) { this.wordNo = wordNo; }
	public String getWord() { return word; }
	public void setWord(String word) { this.word = word; }
	public String getPos() { return pos; }
	public void setPos(String pos) { this.pos = pos; }
	public String getMeaning() { return meaning; }
	public void setMeaning(String meaning) { this.meaning = meaning; }
	public String getGrammar() { return grammar; }
	public void setGrammar(String grammar) { this.grammar = grammar; }
	public String getExample() { return example; }
	public void setExample(String example) { this.example = example; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }

	@Override
	public String toString() {
		return "WordVO [wordNo=" + wordNo + ", word=" + word + ", pos=" + pos + ", meaning=" + meaning + "]";
	}
}
