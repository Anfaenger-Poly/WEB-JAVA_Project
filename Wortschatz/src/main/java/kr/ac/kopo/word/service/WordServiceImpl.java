package kr.ac.kopo.word.service;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import kr.ac.kopo.common.dao.AuditDAO;
import kr.ac.kopo.common.dao.AuditDAOImpl;
import kr.ac.kopo.util.CsvParser;
import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.util.Page;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.util.TransactionManager;
import kr.ac.kopo.word.dao.WordDAO;
import kr.ac.kopo.word.dao.WordDAOImpl;
import kr.ac.kopo.word.vo.WordVO;
import kr.ac.kopo.wordbook.dao.WordbookDAO;
import kr.ac.kopo.wordbook.dao.WordbookDAOImpl;

public class WordServiceImpl implements WordService {

	public static final int PAGE_SIZE = 20;
	private static final int CSV_MAX_BYTES = 5 * 1024 * 1024;
	private static final int CSV_MAX_ROWS = 5000;
	private static final List<String> CSV_HEADER = List.of("단어", "품사", "뜻", "문법정보", "예문");

	private WordDAO wordDao;
	private WordbookDAO wordbookDao;
	private AuditDAO auditDao;

	public WordServiceImpl() {
		wordDao = new WordDAOImpl();
		wordbookDao = new WordbookDAOImpl();
		auditDao = new AuditDAOImpl();
	}

	// ------------------------------------------------------------------
	// 회원 : 단어 목록·상세 (F-01, F-02)
	// ------------------------------------------------------------------

	@Override
	public Page<WordVO> getWordList(String keyword, String pos, int page) {
		String kw = TextUtil.trimToNull(keyword);
		String p = TextUtil.trimToNull(pos);
		int pg = Math.max(1, page);
		return TransactionManager.execute(conn -> {
			long total = wordDao.count(conn, kw, p);
			List<WordVO> list = wordDao.search(conn, kw, p, (pg - 1) * PAGE_SIZE, PAGE_SIZE);
			return new Page<>(list, pg, PAGE_SIZE, total);
		});
	}

	@Override
	public WordVO getWord(long wordNo) {
		WordVO word = TransactionManager.execute(conn -> wordDao.findByNo(conn, wordNo));
		if (word == null) {
			throw new ServiceException("존재하지 않는 단어입니다.");
		}
		return word;
	}

	@Override
	public long countBooksContaining(long wordNo) {
		return TransactionManager.execute(conn -> wordDao.countBooksContaining(conn, wordNo));
	}

	// ------------------------------------------------------------------
	// 관리자 : 등록·수정·삭제·일괄 등록 (F-29 ~ F-32)
	// ------------------------------------------------------------------

	@Override
	public long addWord(WordVO word, String adminId) {
		String err = WordValidator.validate(word);
		if (err != null) {
			throw new ServiceException(err);
		}
		try {
			return TransactionManager.execute(conn -> {
				if (wordDao.findByWordAndPos(conn, word.getWord(), word.getPos()) != null) {
					throw new ServiceException("같은 단어(단어+품사)가 이미 등록되어 있습니다.");
				}
				long no = wordDao.insert(conn, word);
				auditDao.insert(conn, adminId, "WORD_ADD", "word#" + no + " " + word.getWord() + "(" + word.getPos() + ")", "등록");
				return no;
			});
		} catch (RuntimeException e) {
			throw duplicateOr(e);
		}
	}

	@Override
	public void updateWord(WordVO word, String adminId) {
		String err = WordValidator.validate(word);
		if (err != null) {
			throw new ServiceException(err);
		}
		try {
			TransactionManager.executeVoid(conn -> {
				WordVO same = wordDao.findByWordAndPos(conn, word.getWord(), word.getPos());
				if (same != null && same.getWordNo() != word.getWordNo()) {
					throw new ServiceException("같은 단어(단어+품사)가 이미 등록되어 있습니다.");
				}
				if (wordDao.update(conn, word) == 0) {
					throw new ServiceException("존재하지 않는 단어입니다.");
				}
				auditDao.insert(conn, adminId, "WORD_EDIT", "word#" + word.getWordNo() + " " + word.getWord(), "수정");
			});
		} catch (RuntimeException e) {
			throw duplicateOr(e);
		}
	}

	@Override
	public void deleteWord(long wordNo, String adminId) {
		TransactionManager.executeVoid(conn -> {
			WordVO word = wordDao.findByNo(conn, wordNo);
			if (word == null) {
				throw new ServiceException("이미 삭제된 단어입니다.");
			}
			long books = wordDao.countBooksContaining(conn, wordNo);
			// 단어 + 단어집 항목 + 오답(CASCADE), 문의 연결 번호 해제(SET NULL) 를 한 번에
			wordDao.delete(conn, wordNo);
			wordbookDao.privatizeEmptyBooks(conn);
			auditDao.insert(conn, adminId, "WORD_DELETE", "word#" + wordNo + " " + word.getWord(), "삭제 (영향 단어집 " + books + "개)");
		});
	}

	@Override
	public CsvUploadResult uploadCsv(byte[] bytes, String adminId) {
		if (bytes == null || bytes.length == 0) {
			throw new ServiceException("파일을 선택해 주세요.");
		}
		if (bytes.length > CSV_MAX_BYTES) {
			throw new ServiceException("파일 크기는 5MB 까지 허용됩니다.");
		}

		// 1. UTF-8 (BOM 허용) 엄격하게 해석 : 깨진 바이트가 있으면 전체 거부
		String text;
		try {
			text = StandardCharsets.UTF_8.newDecoder()
					.onMalformedInput(CodingErrorAction.REPORT)
					.onUnmappableCharacter(CodingErrorAction.REPORT)
					.decode(ByteBuffer.wrap(bytes)).toString();
		} catch (CharacterCodingException e) {
			throw new ServiceException("UTF-8 형식의 CSV 파일만 올릴 수 있습니다.");
		}
		if (text.startsWith("﻿")) {
			text = text.substring(1);
		}

		// 2. 헤더·행 수 확인
		List<CsvParser.Row> rows = CsvParser.parse(text);
		if (rows.isEmpty() || !isHeader(rows.get(0))) {
			throw new ServiceException("CSV 첫 줄은 '단어,품사,뜻,문법 정보,예문' 이어야 합니다.");
		}
		List<CsvParser.Row> data = rows.subList(1, rows.size());
		if (data.size() > CSV_MAX_ROWS) {
			throw new ServiceException("행 수는 헤더를 제외하고 5,000행까지 허용됩니다.");
		}

		// 3. 행별 검증 후 오류 없는 행만 한 번의 처리로 저장
		CsvUploadResult result = new CsvUploadResult();
		try {
			TransactionManager.executeVoid(conn -> {
				Set<String> seen = new HashSet<>();
				List<WordVO> toInsert = new ArrayList<>();
				for (CsvParser.Row row : data) {
					if (row.malformed) {
						result.addSkipped(row.lineNo, "형식 오류(따옴표)");
						continue;
					}
					if (row.cells.size() != 5) {
						result.addSkipped(row.lineNo, "열 개수가 5개가 아님");
						continue;
					}
					WordVO w = new WordVO(row.cells.get(0), row.cells.get(1), row.cells.get(2), row.cells.get(3), row.cells.get(4));
					String err = WordValidator.validate(w);
					if (err != null) {
						result.addSkipped(row.lineNo, err);
						continue;
					}
					String key = w.getWord() + "\u0000" + w.getPos();
					if (!seen.add(key)) {
						result.addSkipped(row.lineNo, "파일 안에서 중복된 단어");
						continue;
					}
					if (wordDao.findByWordAndPos(conn, w.getWord(), w.getPos()) != null) {
						result.addSkipped(row.lineNo, "이미 등록된 단어");
						continue;
					}
					toInsert.add(w);
				}
				for (WordVO w : toInsert) {
					wordDao.insert(conn, w);
				}
				result.setSuccessCount(toInsert.size());
				auditDao.insert(conn, adminId, "WORD_BULK_ADD", "CSV " + data.size() + "행",
						"등록 " + toInsert.size() + "건, 건너뜀 " + result.getSkipped().size() + "건");
			});
		} catch (ServiceException e) {
			throw e;
		} catch (RuntimeException e) {
			e.printStackTrace();
			throw new ServiceException("저장 중 DB 오류가 발생하여 전체 등록을 취소했습니다. 파일을 다시 올려 주세요.");
		}
		return result;
	}

	private boolean isHeader(CsvParser.Row row) {
		if (row.cells.size() != CSV_HEADER.size()) {
			return false;
		}
		for (int i = 0; i < CSV_HEADER.size(); i++) {
			if (!CSV_HEADER.get(i).equals(row.cells.get(i).replaceAll("\\s", ""))) {
				return false;
			}
		}
		return true;
	}

	private RuntimeException duplicateOr(RuntimeException e) {
		if (JdbcUtil.isUniqueViolation(e)) {
			return new ServiceException("같은 단어(단어+품사)가 이미 등록되어 있습니다.");
		}
		return e;
	}
}
