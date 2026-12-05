package kr.ac.kopo.word.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.word.vo.WordVO;

public class WordDAOImpl implements WordDAO {

	private static final String COLUMNS =
			"word_no, word, pos, meaning, grammar, example, TO_CHAR(reg_date, 'YYYY-MM-DD') AS reg_date ";

	/** 검색 조건 : 검색어가 비어 있으면 검색어 조건만 생략, 품사 조건은 그대로 (WORD-001) */
	private static final String SEARCH_WHERE =
			" WHERE (? IS NULL OR INSTR(LOWER(word), LOWER(?)) > 0 OR INSTR(meaning, ?) > 0) "
			+ "  AND (? IS NULL OR pos = ?) ";

	public static WordVO map(ResultSet rs) throws SQLException {
		WordVO w = new WordVO();
		w.setWordNo(rs.getLong("word_no"));
		w.setWord(rs.getString("word"));
		w.setPos(rs.getString("pos"));
		w.setMeaning(rs.getString("meaning"));
		w.setGrammar(rs.getString("grammar"));
		w.setExample(rs.getString("example"));
		w.setRegDate(rs.getString("reg_date"));
		return w;
	}

	@Override
	public List<WordVO> search(Connection conn, String keyword, String pos, int offset, int size) throws SQLException {
		String sql  = "SELECT " + COLUMNS + " FROM word " + SEARCH_WHERE;
		       sql += " ORDER BY NLSSORT(word, 'NLS_SORT=GERMAN'), word_no ";
		       sql += " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";
		return JdbcUtil.queryList(conn, sql, WordDAOImpl::map, keyword, keyword, keyword, pos, pos, offset, size);
	}

	@Override
	public long count(Connection conn, String keyword, String pos) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT COUNT(*) FROM word " + SEARCH_WHERE, keyword, keyword, keyword, pos, pos);
	}

	@Override
	public WordVO findByNo(Connection conn, long wordNo) throws SQLException {
		return JdbcUtil.queryOne(conn, "SELECT " + COLUMNS + " FROM word WHERE word_no = ?", WordDAOImpl::map, wordNo);
	}

	@Override
	public WordVO findByWordAndPos(Connection conn, String word, String pos) throws SQLException {
		String sql = "SELECT " + COLUMNS + " FROM word WHERE word = ? AND pos = ?";
		return JdbcUtil.queryOne(conn, sql, WordDAOImpl::map, word, pos);
	}

	/** 시험 오답 보기 후보 (공용 단어 전체) */
	@Override
	public List<WordVO> findAll(Connection conn) throws SQLException {
		return JdbcUtil.queryList(conn, "SELECT " + COLUMNS + " FROM word", WordDAOImpl::map);
	}

	@Override
	public long insert(Connection conn, WordVO w) throws SQLException {
		long no = JdbcUtil.nextVal(conn, "seq_word_no");
		String sql  = "INSERT INTO word(word_no, word, pos, meaning, grammar, example) ";
		       sql += "VALUES (?, ?, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, no, w.getWord(), w.getPos(), w.getMeaning(), w.getGrammar(), w.getExample());
		return no;
	}

	@Override
	public int update(Connection conn, WordVO w) throws SQLException {
		String sql  = "UPDATE word SET word = ?, pos = ?, meaning = ?, grammar = ?, example = ? ";
		       sql += " WHERE word_no = ? ";
		return JdbcUtil.update(conn, sql, w.getWord(), w.getPos(), w.getMeaning(), w.getGrammar(), w.getExample(), w.getWordNo());
	}

	@Override
	public int delete(Connection conn, long wordNo) throws SQLException {
		// 단어집 항목 -> 오답 목록은 FK CASCADE 로 함께 삭제, 문의의 연결 번호는 SET NULL
		return JdbcUtil.update(conn, "DELETE FROM word WHERE word_no = ?", wordNo);
	}

	@Override
	public long countBooksContaining(Connection conn, long wordNo) throws SQLException {
		return JdbcUtil.queryLong(conn, "SELECT COUNT(*) FROM wordbook_word WHERE word_no = ?", wordNo);
	}
}
