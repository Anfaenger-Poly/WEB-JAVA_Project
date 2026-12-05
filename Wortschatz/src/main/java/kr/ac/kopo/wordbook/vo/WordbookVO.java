package kr.ac.kopo.wordbook.vo;

public class WordbookVO {

	private long bookNo;
	private long memberNo;
	private String ownerId;
	private String name;
	private String description;
	private String isPublic;      // Y / N
	private String publicAt;
	private String srcBookName;   // 복사본의 출처 단어집 이름
	private String srcOwnerId;    // 복사본의 출처 작성자 아이디
	private String regDate;
	private long wordCount;

	public boolean isPublicBook() {
		return "Y".equals(isPublic);
	}

	public boolean isCopied() {
		return srcBookName != null;
	}

	public long getBookNo() { return bookNo; }
	public void setBookNo(long bookNo) { this.bookNo = bookNo; }
	public long getMemberNo() { return memberNo; }
	public void setMemberNo(long memberNo) { this.memberNo = memberNo; }
	public String getOwnerId() { return ownerId; }
	public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getIsPublic() { return isPublic; }
	public void setIsPublic(String isPublic) { this.isPublic = isPublic; }
	public String getPublicAt() { return publicAt; }
	public void setPublicAt(String publicAt) { this.publicAt = publicAt; }
	public String getSrcBookName() { return srcBookName; }
	public void setSrcBookName(String srcBookName) { this.srcBookName = srcBookName; }
	public String getSrcOwnerId() { return srcOwnerId; }
	public void setSrcOwnerId(String srcOwnerId) { this.srcOwnerId = srcOwnerId; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
	public long getWordCount() { return wordCount; }
	public void setWordCount(long wordCount) { this.wordCount = wordCount; }
}
