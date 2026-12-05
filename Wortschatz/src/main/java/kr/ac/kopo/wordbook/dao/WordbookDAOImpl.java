package kr.ac.kopo.wordbook.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.word.dao.WordDAOImpl;
import kr.ac.kopo.word.vo.WordVO;
import kr.ac.kopo.wordbook.vo.WordbookVO;

public class WordbookDAOImpl implements WordbookDAO {

	private static final String COLUMNS =
			"b.book_no, b.member_no, m.id AS owner_id, b.name, b.description, b.is_public, "
			+ "TO_CHAR(b.public_at, 'YYYY-MM-DD') AS public_at, b.src_book_name, b.src_owner_id, "
			+ "TO_CHAR(b.reg_date, 'YYYY-MM-DD') AS reg_date, "
			+ "(SELECT COUNT(*) FROM wordbook_word ww WHERE ww.book_no = b.book_no) AS word_count ";

	private static final String FROM = " FROM wordbook b JOIN member m ON m.member_no = b.member_no ";

	private WordbookVO map(ResultSet rs) throws SQLException {
		WordbookVO b = new WordbookVO();
		b.setBookNo(rs.getLong("book_no"));
		b.setMemberNo(rs.getLong("member_no"));
		b.setOwnerId(rs.getString("owner_id"));
		b.setName(rs.getString("name"));
		b.setDescription(rs.getString("description"));
		b.setIsPublic(rs.getString("is_public"));
		b.setPublicAt(rs.getString("public_at"));
		b.setSrcBookName(rs.getString("src_book_name"));
		b.setSrcOwnerId(rs.getString("src_owner_id"));
		b.setRegDate(rs.getString("reg_date"));
		b.setWordCount(rs.getLong("word_count"));
		return b;
	}

	@Override
	public long insert(Connection conn, WordbookVO b) throws SQLException {
		long no = JdbcUtil.nextVal(conn, "seq_book_no");
		String sql  = "INSERT INTO wordbook(book_no, member_no, name, description, src_book_name, src_owner_id) ";
		       sql += "VALUES (?, ?, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, no, b.getMemberNo(), b.getName(), b.getDescription(), b.getSrcBookName(), b.getSrcOwnerId());
		return no;
	}

	/** 내 단어집 목록 (최신순) */
	@Override
	public List<WordbookVO> findByMember(Connection conn, long memberNo) throws SQLException {
		String sql = "SELECT " + COLUMNS + FROM + " WHERE b.member_no = ? ORDER BY b.reg_date DESC, b.book_no DESC";
		return JdbcUtil.queryList(conn, sql, this::map, memberNo);
	}

	@Override
	public WordbookVO findByNo(Connection conn, long bookNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + FROM + " WHERE b.book_no = ?", this::map, bookNo);
	}

	/**
	 * 단어집 행 잠금 (SELECT ... FOR UPDATE)
	 * 공개 전환·복사·삭제·단어 빼기·시험 제출이 같은 단어집을 동시에 다룰 때 먼저 잠근 쪽부터 차례로 처리된다.
	 * @return 단어집 소유 회원 번호와 공개 여부만 채운 VO (없으면 null)
	 */
	@Override
	public WordbookVO lock(Connection conn, long bookNo) throws SQLException {
		String sql = "SELECT book_no, member_no, name, is_public FROM wordbook WHERE book_no = ? FOR UPDATE";
		return JdbcUtil.queryOne(conn, sql, rs -> {
			WordbookVO b = new WordbookVO();
			b.setBookNo(rs.getLong("book_no"));
			b.setMemberNo(rs.getLong("member_no"));
			b.setName(rs.getString("name"));
			b.setIsPublic(rs.getString("is_public"));
			return b;
		}, bookNo);
	}

	@Override
	public int updateInfo(Connection conn, long bookNo, long memberNo, String name, String description) throws SQLException {
		String sql = "UPDATE wordbook SET name = ?, description = ? WHERE book_no = ? AND member_no = ?";
		return JdbcUtil.update(conn, sql, name, description, bookNo, memberNo);
	}

	@Override
	public int delete(Connection conn, long bookNo, long memberNo) throws SQLException {
		// 항목·오답은 CASCADE, 시험 기록의 단어집 연결은 SET NULL
		return JdbcUtil.update(conn, "DELETE FROM wordbook WHERE book_no = ? AND member_no = ?", bookNo, memberNo);
	}

	/** 공개 전환 : 단어가 1개 이상일 때만 */
	@Override
	public int setPublic(Connection conn, long bookNo, long memberNo) throws SQLException {
		String sql  = "UPDATE wordbook SET is_public = 'Y', public_at = SYSTIMESTAMP ";
		       sql += " WHERE book_no = ? AND member_no = ? ";
		       sql += "   AND EXISTS (SELECT 1 FROM wordbook_word WHERE book_no = ?) ";
		return JdbcUtil.update(conn, sql, bookNo, memberNo, bookNo);
	}

	@Override
	public int setPrivate(Connection conn, long bookNo, long memberNo) throws SQLException {
		String sql = "UPDATE wordbook SET is_public = 'N', public_at = NULL WHERE book_no = ? AND member_no = ?";
		return JdbcUtil.update(conn, sql, bookNo, memberNo);
	}

	/** 단어집이 비었으면 비공개로 (BOOK-005) */
	@Override
	public int privatizeIfEmpty(Connection conn, long bookNo) throws SQLException {
		String sql  = "UPDATE wordbook SET is_public = 'N', public_at = NULL ";
		       sql += " WHERE book_no = ? AND is_public = 'Y' ";
		       sql += "   AND NOT EXISTS (SELECT 1 FROM wordbook_word WHERE book_no = ?) ";
		return JdbcUtil.update(conn, sql, bookNo, bookNo);
	}

	/** 공용 단어 삭제로 비게 된 공개 단어집을 모두 비공개로 (ADMIN-007) */
	@Override
	public int privatizeEmptyBooks(Connection conn) throws SQLException {
		String sql  = "UPDATE wordbook b SET is_public = 'N', public_at = NULL ";
		       sql += " WHERE is_public = 'Y' ";
		       sql += "   AND NOT EXISTS (SELECT 1 FROM wordbook_word ww WHERE ww.book_no = b.book_no) ";
		return JdbcUtil.update(conn, sql);
	}

	/** 공개 단어집 목록 : 다른 회원 것만, 이름 또는 작성자 아이디 검색, 최근 공개순 */
	@Override
	public List<WordbookVO> findPublic(Connection conn, String keyword, long exceptMemberNo) throws SQLException {
		String sql  = "SELECT " + COLUMNS + FROM;
		       sql += " WHERE b.is_public = 'Y' AND b.member_no <> ? ";
		       sql += "   AND (? IS NULL OR INSTR(LOWER(b.name), LOWER(?)) > 0 OR INSTR(LOWER(m.id), LOWER(?)) > 0) ";
		       sql += " ORDER BY b.public_at DESC, b.book_no DESC ";
		return JdbcUtil.queryList(conn, sql, this::map, exceptMemberNo, keyword, keyword, keyword);
	}

	@Override
	public long countByMember(Connection conn, long memberNo) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT COUNT(*) FROM wordbook WHERE member_no = ?", memberNo);
	}

	@Override
	public long countWords(Connection conn, long bookNo) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT COUNT(*) FROM wordbook_word WHERE book_no = ?", bookNo);
	}

	// ------------------------------------------------------------------
	// 단어집 항목 (WORDBOOK_WORD)
	// ------------------------------------------------------------------

	@Override
	public List<WordVO> findWords(Connection conn, long bookNo) throws SQLException {
		String sql  = "SELECT w.word_no, w.word, w.pos, w.meaning, w.grammar, w.example, TO_CHAR(w.reg_date, 'YYYY-MM-DD') AS reg_date ";
		       sql += "  FROM wordbook_word ww JOIN word w ON w.word_no = ww.word_no ";
		       sql += " WHERE ww.book_no = ? ";
		       sql += " ORDER BY NLSSORT(w.word, 'NLS_SORT=GERMAN'), w.word_no ";
		return JdbcUtil.queryList(conn, sql, WordDAOImpl::map, bookNo);
	}

	@Override
	public boolean containsWord(Connection conn, long bookNo, long wordNo) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT COUNT(*) FROM wordbook_word WHERE book_no = ? AND word_no = ?", bookNo, wordNo) > 0;
	}

	/** 단어 담기 : 단어가 존재하고 아직 담기지 않았을 때만 (담겼으면 1) */
	@Override
	public int insertWord(Connection conn, long bookNo, long wordNo) throws SQLException {
		String sql  = "INSERT INTO wordbook_word(book_no, word_no) ";
		       sql += "SELECT ?, word_no FROM word w WHERE w.word_no = ? ";
		       sql += "   AND NOT EXISTS (SELECT 1 FROM wordbook_word WHERE book_no = ? AND word_no = ?) ";
		try {
			return JdbcUtil.update(conn, sql, bookNo, wordNo, bookNo, wordNo);
		} catch (SQLException e) {
			if (JdbcUtil.isUniqueViolation(e)) {
				return 0;
			}
			throw e;
		}
	}

	/** 단어 빼기 (오답 목록은 FK CASCADE 로 함께 삭제) */
	@Override
	public int deleteWord(Connection conn, long bookNo, long wordNo) throws SQLException {
		return JdbcUtil.update(conn, "DELETE FROM wordbook_word WHERE book_no = ? AND word_no = ?", bookNo, wordNo);
	}

	/** 복사 : 원본 단어집의 구성만 새 단어집으로 */
	@Override
	public int copyWords(Connection conn, long srcBookNo, long newBookNo) throws SQLException {
		String sql = "INSERT INTO wordbook_word(book_no, word_no) SELECT ?, word_no FROM wordbook_word WHERE book_no = ?";
		return JdbcUtil.update(conn, sql, newBookNo, srcBookNo);
	}
}
