package kr.ac.kopo.test.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.test.vo.WrongWordVO;
import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.word.dao.WordDAOImpl;
import kr.ac.kopo.word.vo.WordVO;

public class WrongWordDAOImpl implements WrongWordDAO {

	@Override
	public List<WrongWordVO> findByBook(Connection conn, long bookNo) throws SQLException {
		String sql  = "SELECT ww.book_no, ww.word_no, w.word, w.pos, w.meaning, ww.wrong_cnt, ";
		       sql += "       TO_CHAR(ww.last_wrong_at, 'YYYY-MM-DD') AS last_wrong_at ";
		       sql += "  FROM wrong_word ww JOIN word w ON w.word_no = ww.word_no ";
		       sql += " WHERE ww.book_no = ? ";
		       sql += " ORDER BY ww.wrong_cnt DESC, ww.last_wrong_at DESC ";
		return JdbcUtil.queryList(conn, sql, rs -> {
			WrongWordVO v = new WrongWordVO();
			v.setBookNo(rs.getLong("book_no"));
			v.setWordNo(rs.getLong("word_no"));
			v.setWord(rs.getString("word"));
			v.setPos(rs.getString("pos"));
			v.setMeaning(rs.getString("meaning"));
			v.setWrongCnt(rs.getInt("wrong_cnt"));
			v.setLastWrongAt(rs.getString("last_wrong_at"));
			return v;
		}, bookNo);
	}

	/** 오답 다시 풀기 출제 대상 단어 */
	@Override
	public List<WordVO> findWrongWords(Connection conn, long bookNo) throws SQLException {
		String sql  = "SELECT w.word_no, w.word, w.pos, w.meaning, w.grammar, w.example, TO_CHAR(w.reg_date, 'YYYY-MM-DD') AS reg_date ";
		       sql += "  FROM wrong_word ww JOIN word w ON w.word_no = ww.word_no ";
		       sql += " WHERE ww.book_no = ? ";
		return JdbcUtil.queryList(conn, sql, WordDAOImpl::map, bookNo);
	}

	/**
	 * 틀린 단어 등록 (이미 있으면 횟수 +1, 마지막 오답일 갱신)
	 * USING 절이 단어집 항목을 기준으로 하므로, 단어집에 지금 담겨 있는 단어만 반영된다.
	 */
	@Override
	public int recordWrong(Connection conn, long bookNo, long wordNo) throws SQLException {
		String sql  = "MERGE INTO wrong_word w ";
		       sql += "USING (SELECT book_no, word_no FROM wordbook_word WHERE book_no = ? AND word_no = ?) s ";
		       sql += "   ON (w.book_no = s.book_no AND w.word_no = s.word_no) ";
		       sql += " WHEN MATCHED THEN UPDATE SET w.wrong_cnt = w.wrong_cnt + 1, w.last_wrong_at = SYSDATE ";
		       sql += " WHEN NOT MATCHED THEN INSERT (book_no, word_no, wrong_cnt, last_wrong_at) VALUES (s.book_no, s.word_no, 1, SYSDATE) ";
		return JdbcUtil.update(conn, sql, bookNo, wordNo);
	}

	/** 맞힌 단어는 오답 목록에서 해소 */
	@Override
	public int resolve(Connection conn, long bookNo, long wordNo) throws SQLException {
		return JdbcUtil.update(conn, "DELETE FROM wrong_word WHERE book_no = ? AND word_no = ?", bookNo, wordNo);
	}
}
