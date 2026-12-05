package kr.ac.kopo.test.service;

import java.util.List;
import java.util.Map;
import kr.ac.kopo.test.vo.QuestionVO;
import kr.ac.kopo.test.vo.TestVO;
import kr.ac.kopo.test.vo.WrongWordVO;
import kr.ac.kopo.word.vo.WordVO;

public interface TestService {

	int countAvailable(long memberNo, long bookNo, String type);

	StartResult start(long memberNo, long bookNo, String type, int requested, int confirmedCount);

	TestVO getMyTest(long memberNo, long testNo);

	List<QuestionVO> getQuestionsForSolve(long memberNo, long testNo);

	boolean saveAnswer(long memberNo, long testNo, int questionNo, int selectedIdx);

	long submit(long memberNo, long testNo, Map<Integer, Integer> answers);

	List<QuestionVO> getResultQuestions(long memberNo, long testNo);

	List<TestVO> getHistory(long memberNo);

	List<WrongWordVO> getWrongWords(long memberNo, long bookNo);

}
