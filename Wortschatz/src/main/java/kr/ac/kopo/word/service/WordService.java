package kr.ac.kopo.word.service;

import java.util.List;
import kr.ac.kopo.util.Page;
import kr.ac.kopo.word.vo.WordVO;

public interface WordService {

	Page<WordVO> getWordList(String keyword, String pos, int page);

	WordVO getWord(long wordNo);

	long countBooksContaining(long wordNo);

	long addWord(WordVO word, String adminId);

	void updateWord(WordVO word, String adminId);

	void deleteWord(long wordNo, String adminId);

	CsvUploadResult uploadCsv(byte[] bytes, String adminId);

}
