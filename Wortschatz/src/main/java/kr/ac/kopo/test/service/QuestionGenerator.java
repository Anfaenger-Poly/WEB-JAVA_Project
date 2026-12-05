package kr.ac.kopo.test.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import kr.ac.kopo.test.vo.QuestionVO;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.word.vo.WordVO;

/**
 * 4지선다 문항 만들기 (TEST-002)
 *
 *  - 출제 단어는 중복 없이 랜덤
 *  - 문항마다 '독일어 -> 뜻' / '뜻 -> 독일어' 를 무작위로
 *  - 오답 보기 3개는 공용 단어에서 같은 품사를 우선, 부족하면 다른 품사로 보충
 *  - 정답과 표기가 같거나 뜻이 하나라도 겹치는 후보, 이미 고른 보기와 같은 내용인 후보는 제외
 *  - 보기 4개를 못 만들면 반대 방향으로 다시 시도, 그래도 안 되면 그 단어는 출제 제외
 */
public class QuestionGenerator {

	public static final String DE_TO_KO = "DE_TO_KO";
	public static final String KO_TO_DE = "KO_TO_DE";

	/**
	 * @param candidates 출제 대상 단어 (단어집 또는 오답 목록)
	 * @param pool       오답 보기 후보 (공용 단어 전체)
	 * @param limit      만들 문항 수 상한
	 * @return 만든 문항 (testNo 는 비어 있음, 문항 번호는 1부터)
	 */
	public static List<QuestionVO> generate(List<WordVO> candidates, List<WordVO> pool, int limit) {
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		List<WordVO> targets = new ArrayList<>(candidates);
		Collections.shuffle(targets, rnd);

		List<QuestionVO> result = new ArrayList<>();
		for (WordVO target : targets) {
			if (result.size() >= limit) {
				break;
			}
			String first = rnd.nextBoolean() ? DE_TO_KO : KO_TO_DE;
			String second = DE_TO_KO.equals(first) ? KO_TO_DE : DE_TO_KO;

			QuestionVO q = build(target, pool, first, rnd);
			if (q == null) {
				q = build(target, pool, second, rnd);
			}
			if (q != null) {
				q.setQuestionNo(result.size() + 1);
				result.add(q);
			}
		}
		return result;
	}

	/** 출제 가능한 문항 수 */
	public static int countAvailable(List<WordVO> candidates, List<WordVO> pool) {
		return generate(candidates, pool, Integer.MAX_VALUE).size();
	}

	private static QuestionVO build(WordVO target, List<WordVO> pool, String direction, ThreadLocalRandom rnd) {
		Set<String> targetMeanings = TextUtil.meaningSet(target.getMeaning());

		// 같은 품사 먼저, 그다음 다른 품사 (각각 섞어서)
		List<WordVO> samePos = new ArrayList<>();
		List<WordVO> otherPos = new ArrayList<>();
		for (WordVO w : pool) {
			if (w.getWordNo() == target.getWordNo()) {
				continue;
			}
			(w.getPos().equals(target.getPos()) ? samePos : otherPos).add(w);
		}
		Collections.shuffle(samePos, rnd);
		Collections.shuffle(otherPos, rnd);
		List<WordVO> ordered = new ArrayList<>(samePos);
		ordered.addAll(otherPos);

		List<WordVO> picked = new ArrayList<>();
		Set<String> usedWords = new HashSet<>();
		Set<String> usedMeanings = new HashSet<>(targetMeanings);
		usedWords.add(target.getWord());

		for (WordVO cand : ordered) {
			if (picked.size() == 3) {
				break;
			}
			Set<String> cm = TextUtil.meaningSet(cand.getMeaning());
			if (usedWords.contains(cand.getWord())) {
				continue;                       // 같은 표기
			}
			if (!Collections.disjoint(cm, usedMeanings)) {
				continue;                       // 정답 또는 다른 보기와 뜻이 겹침
			}
			picked.add(cand);
			usedWords.add(cand.getWord());
			usedMeanings.addAll(cm);
		}
		if (picked.size() < 3) {
			return null;
		}

		boolean deToKo = DE_TO_KO.equals(direction);
		List<String> choices = new ArrayList<>();
		choices.add(deToKo ? target.getMeaning() : target.getWord());
		for (WordVO p : picked) {
			choices.add(deToKo ? p.getMeaning() : p.getWord());
		}
		String answer = choices.get(0);
		Collections.shuffle(choices, rnd);

		QuestionVO q = new QuestionVO();
		q.setWordNo(target.getWordNo());
		q.setDirection(direction);
		q.setQuestion(deToKo ? target.getWord() : target.getMeaning());
		q.setChoices(choices);
		q.setAnswerIdx(choices.indexOf(answer) + 1);
		return q;
	}
}
