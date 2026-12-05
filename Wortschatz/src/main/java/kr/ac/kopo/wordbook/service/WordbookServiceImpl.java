package kr.ac.kopo.wordbook.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import kr.ac.kopo.test.dao.TestDAO;
import kr.ac.kopo.test.dao.TestDAOImpl;
import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.util.TransactionManager;
import kr.ac.kopo.word.vo.WordVO;
import kr.ac.kopo.wordbook.dao.WordbookDAO;
import kr.ac.kopo.wordbook.dao.WordbookDAOImpl;
import kr.ac.kopo.wordbook.vo.WordbookVO;

public class WordbookServiceImpl implements WordbookService {

	private static final String NOT_FOUND = "단어집을 찾을 수 없습니다.";
	private static final String DUP_NAME = "같은 이름의 단어집이 이미 있습니다. 다른 이름을 입력해 주세요.";

	private WordbookDAO wordbookDao;
	private TestDAO testDao;

	public WordbookServiceImpl() {
		wordbookDao = new WordbookDAOImpl();
		testDao = new TestDAOImpl();
	}

	@Override
	public List<WordbookVO> getMyBooks(long memberNo) {
		return TransactionManager.execute(conn -> wordbookDao.findByMember(conn, memberNo));
	}

	/** F-09 단어집 만들기 (고른 단어가 있으면 함께 담음) */
	@Override
	public long create(long memberNo, String name, String description, List<Long> wordNos) {
		String n = checkName(name);
		String d = checkDescription(description);
		try {
			return TransactionManager.execute(conn -> {
				WordbookVO b = new WordbookVO();
				b.setMemberNo(memberNo);
				b.setName(n);
				b.setDescription(d);
				long bookNo = wordbookDao.insert(conn, b);
				for (Long wordNo : wordNos) {
					wordbookDao.insertWord(conn, bookNo, wordNo);
				}
				return bookNo;
			});
		} catch (RuntimeException e) {
			throw dupNameOr(e);
		}
	}

	/** 본인 단어집 조회 (본인이 아니면 존재 여부도 알려 주지 않음) */
	@Override
	public WordbookVO getMyBook(long memberNo, long bookNo) {
		WordbookVO b = TransactionManager.execute(conn -> wordbookDao.findByNo(conn, bookNo));
		if (b == null || b.getMemberNo() != memberNo) {
			throw new ServiceException(NOT_FOUND);
		}
		return b;
	}

	@Override
	public List<WordVO> getBookWords(long bookNo) {
		return TransactionManager.execute(conn -> wordbookDao.findWords(conn, bookNo));
	}

	@Override
	public void update(long memberNo, long bookNo, String name, String description) {
		String n = checkName(name);
		String d = checkDescription(description);
		try {
			TransactionManager.executeVoid(conn -> {
				if (wordbookDao.updateInfo(conn, bookNo, memberNo, n, d) == 0) {
					throw new ServiceException(NOT_FOUND);
				}
			});
		} catch (RuntimeException e) {
			throw dupNameOr(e);
		}
	}

	/** 삭제 : 진행 중 시험은 '종료(단어집 삭제)', 항목·오답 삭제, 시험 기록은 이름과 함께 유지 */
	@Override
	public void delete(long memberNo, long bookNo) {
		TransactionManager.executeVoid(conn -> {
			lockMine(conn, memberNo, bookNo);
			testDao.endInProgressOfBook(conn, bookNo, "BOOK_DELETED");
			wordbookDao.delete(conn, bookNo, memberNo);
		});
	}

	/** F-12 단어 담기 : 이미 담긴 단어, 삭제된 단어, 요청 안의 중복은 건너뜀 */
	@Override
	public String addWords(long memberNo, long bookNo, String[] rawWordNos) {
		if (rawWordNos == null || rawWordNos.length == 0) {
			throw new ServiceException("담을 단어를 선택해 주세요.");
		}
		return TransactionManager.execute(conn -> {
			lockMine(conn, memberNo, bookNo);
			int added = 0, already = 0, missing = 0, duplicated = 0;
			Set<Long> seen = new HashSet<>();
			for (String raw : rawWordNos) {
				long wordNo = TextUtil.parseLong(raw, -1);
				if (!seen.add(wordNo)) {
					duplicated++;
				} else if (wordbookDao.containsWord(conn, bookNo, wordNo)) {
					already++;
				} else if (wordbookDao.insertWord(conn, bookNo, wordNo) == 1) {
					added++;
				} else {
					missing++;
				}
			}
			StringBuilder msg = new StringBuilder(added + "개를 담았습니다.");
			int skipped = already + missing + duplicated;
			if (skipped > 0) {
				msg.append(" 건너뜀 ").append(skipped).append("개 (");
				msg.append("이미 담김 ").append(already).append(", 없는 단어 ").append(missing);
				msg.append(", 요청 중복 ").append(duplicated).append(")");
			}
			return msg.toString();
		});
	}

	/** F-13 단어 빼기 : 오답 목록에서도 제거, 비게 되면 비공개 */
	@Override
	public String removeWords(long memberNo, long bookNo, List<Long> wordNos) {
		if (wordNos.isEmpty()) {
			throw new ServiceException("뺄 단어를 선택해 주세요.");
		}
		return TransactionManager.execute(conn -> {
			lockMine(conn, memberNo, bookNo);
			int removed = 0;
			for (Long wordNo : wordNos) {
				removed += wordbookDao.deleteWord(conn, bookNo, wordNo);
			}
			boolean privatized = wordbookDao.privatizeIfEmpty(conn, bookNo) > 0;
			String msg = removed + "개를 뺐습니다.";
			if (removed < wordNos.size()) {
				msg += " (이미 빠져 있던 " + (wordNos.size() - removed) + "개는 건너뜀)";
			}
			if (privatized) {
				msg += " 단어집이 비어 비공개로 바뀌었습니다.";
			}
			return msg;
		});
	}

	/** F-14 공개 설정 */
	@Override
	public void setVisibility(long memberNo, long bookNo, boolean makePublic) {
		TransactionManager.executeVoid(conn -> {
			lockMine(conn, memberNo, bookNo);
			if (makePublic) {
				if (wordbookDao.setPublic(conn, bookNo, memberNo) == 0) {
					throw new ServiceException("빈 단어집은 공개할 수 없습니다. 단어를 먼저 담아 주세요.");
				}
			} else {
				wordbookDao.setPrivate(conn, bookNo, memberNo);
			}
		});
	}

	/** F-15 공개 단어집 목록 (다른 회원의 것만) */
	@Override
	public List<WordbookVO> getPublicBooks(String keyword, long memberNo) {
		String kw = TextUtil.trimToNull(keyword);
		return TransactionManager.execute(conn -> wordbookDao.findPublic(conn, kw, memberNo));
	}

	/** 공개 단어집 열람 : 열람 요청 때 공개 상태를 다시 확인 */
	@Override
	public WordbookVO getPublicBook(long bookNo) {
		WordbookVO b = TransactionManager.execute(conn -> wordbookDao.findByNo(conn, bookNo));
		if (b == null || !b.isPublicBook()) {
			throw new ServiceException("공개되지 않았거나 삭제된 단어집입니다.");
		}
		return b;
	}

	/**
	 * F-16 공개 단어집 복사
	 * 원본 행을 잠근 뒤 공개 상태를 확인하고 복사 -> 원본의 비공개 전환·삭제와 겹치면 먼저 확정된 쪽만 반영
	 */
	@Override
	public long copy(long memberNo, long srcBookNo, String newName) {
		String n = checkName(newName);
		try {
			return TransactionManager.execute(conn -> {
				WordbookVO src = wordbookDao.lock(conn, srcBookNo);
				if (src == null || !src.isPublicBook()) {
					throw new ServiceException("공개되지 않았거나 삭제된 단어집은 복사할 수 없습니다.");
				}
				if (src.getMemberNo() == memberNo) {
					throw new ServiceException("본인의 단어집은 복사할 수 없습니다.");
				}
				if (wordbookDao.countWords(conn, srcBookNo) == 0) {
					throw new ServiceException("비어 있는 단어집은 복사할 수 없습니다.");
				}
				WordbookVO full = wordbookDao.findByNo(conn, srcBookNo);

				WordbookVO copy = new WordbookVO();
				copy.setMemberNo(memberNo);
				copy.setName(n);
				copy.setDescription(full.getDescription());
				copy.setSrcBookName(full.getName());
				copy.setSrcOwnerId(full.getOwnerId());
				long newBookNo = wordbookDao.insert(conn, copy);
				wordbookDao.copyWords(conn, srcBookNo, newBookNo);
				return newBookNo;
			});
		} catch (RuntimeException e) {
			throw dupNameOr(e);
		}
	}

	// ------------------------------------------------------------------

	private void lockMine(java.sql.Connection conn, long memberNo, long bookNo) throws java.sql.SQLException {
		WordbookVO b = wordbookDao.lock(conn, bookNo);
		if (b == null || b.getMemberNo() != memberNo) {
			throw new ServiceException(NOT_FOUND);
		}
	}

	private String checkName(String name) {
		String n = TextUtil.nfc(TextUtil.trim(name));
		if (TextUtil.isBlank(n)) {
			throw new ServiceException("단어집 이름을 입력해 주세요.");
		}
		if (n.length() > 100) {
			throw new ServiceException("단어집 이름은 100자 이하로 입력해 주세요.");
		}
		return n;
	}

	private String checkDescription(String description) {
		String d = TextUtil.trimToNull(description);
		if (d != null && d.length() > 500) {
			throw new ServiceException("설명은 500자 이하로 입력해 주세요.");
		}
		return d;
	}

	private RuntimeException dupNameOr(RuntimeException e) {
		return JdbcUtil.isUniqueViolation(e) ? new ServiceException(DUP_NAME) : e;
	}
}
