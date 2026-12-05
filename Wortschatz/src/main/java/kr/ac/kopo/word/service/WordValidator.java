package kr.ac.kopo.word.service;

import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.word.vo.WordVO;

/**
 * 단어 입력값 검증·정규화 (ADMIN-005 규칙 : 단건 등록·수정·CSV·문의 완료에 공통 적용)
 */
public class WordValidator {

	/**
	 * @return 오류 사유 (정상이면 null). 정상이면 vo 의 값이 정규화된 값으로 바뀐다.
	 */
	public static String validate(WordVO vo) {
		String word = TextUtil.normalizeWord(vo.getWord());
		if (TextUtil.isBlank(word)) {
			return "단어를 입력해 주세요.";
		}
		if (word.length() > 100) {
			return "단어는 100자 이하로 입력해 주세요.";
		}
		if (TextUtil.isBlank(vo.getMeaning())) {
			return "뜻을 입력해 주세요.";
		}
		String meaning = TextUtil.normalizeMeaning(vo.getMeaning());
		if (meaning == null) {
			return "뜻에 빈 항목이 있습니다. 여러 뜻은 쉼표로 구분하고, 쉼표 사이를 비워 두지 마세요.";
		}
		if (meaning.length() > 500) {
			return "뜻이 너무 깁니다.";
		}
		if (!TextUtil.isValidPosInput(vo.getPos())) {
			return "품사가 올바르지 않습니다.";
		}
		String grammar = TextUtil.trimToNull(vo.getGrammar());
		String example = TextUtil.trimToNull(vo.getExample());
		if (grammar != null && grammar.length() > 300) {
			return "문법 정보가 너무 깁니다.";
		}
		if (example != null && example.length() > 1000) {
			return "예문이 너무 깁니다.";
		}

		vo.setWord(word);
		vo.setPos(TextUtil.normalizePos(vo.getPos()));
		vo.setMeaning(meaning);
		vo.setGrammar(grammar == null ? null : TextUtil.nfc(grammar));
		vo.setExample(example == null ? null : TextUtil.nfc(example));
		return null;
	}
}
