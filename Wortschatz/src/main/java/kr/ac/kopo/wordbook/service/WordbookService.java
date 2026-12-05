package kr.ac.kopo.wordbook.service;

import java.util.List;
import kr.ac.kopo.word.vo.WordVO;
import kr.ac.kopo.wordbook.vo.WordbookVO;

public interface WordbookService {

	List<WordbookVO> getMyBooks(long memberNo);

	long create(long memberNo, String name, String description, List<Long> wordNos);

	WordbookVO getMyBook(long memberNo, long bookNo);

	List<WordVO> getBookWords(long bookNo);

	void update(long memberNo, long bookNo, String name, String description);

	void delete(long memberNo, long bookNo);

	String addWords(long memberNo, long bookNo, String[] rawWordNos);

	String removeWords(long memberNo, long bookNo, List<Long> wordNos);

	void setVisibility(long memberNo, long bookNo, boolean makePublic);

	List<WordbookVO> getPublicBooks(String keyword, long memberNo);

	WordbookVO getPublicBook(long bookNo);

	long copy(long memberNo, long srcBookNo, String newName);

}
