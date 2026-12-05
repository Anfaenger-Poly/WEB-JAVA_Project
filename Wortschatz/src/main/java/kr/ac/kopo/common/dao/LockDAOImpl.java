package kr.ac.kopo.common.dao;

import java.sql.Connection;
import java.sql.SQLException;

import kr.ac.kopo.util.JdbcUtil;

/**
 * 잠금 카운터 / 출처별 카운터 (SYS-003, DATA-007)
 *   세션이 아니라 DB 에 저장하고, MERGE 한 문장으로 원자적으로 갱신한다.
 *
 *   login_lock   : path = LOGIN / LOOKUP / SUBMIT,  5회 연속 실패 -> 15분 잠금
 *   source_limit : path = FAIL (로그인·답변 조회 실패, 1시간 20회 초과)
 *                         SUBMIT (비밀번호 문의 접수 시도, 1시간 10회 초과) -> 15분 제한
 */
public class LockDAOImpl implements LockDAO {

	public static final int MAX_FAIL = 5;

	@Override
	public boolean isLocked(Connection conn, String path, String idKey) throws SQLException {
		String sql = "SELECT COUNT(*) FROM login_lock WHERE path = ? AND id_key = ? AND unlock_at > SYSTIMESTAMP";
		return JdbcUtil.queryLong(conn, sql, path, idKey) > 0;
	}

	@Override
	public void recordFailure(Connection conn, String path, String idKey) throws SQLException {
		// 잠금 해제 시각이 지난 행은 1부터 다시 센다. 5회가 되면 15분 잠금
		String sql  = "MERGE INTO login_lock l ";
		       sql += "USING (SELECT ? AS path, ? AS id_key FROM dual) s ";
		       sql += "   ON (l.path = s.path AND l.id_key = s.id_key) ";
		       sql += " WHEN MATCHED THEN UPDATE SET ";
		       sql += "      l.fail_cnt  = CASE WHEN l.unlock_at <= SYSTIMESTAMP THEN 1 ELSE l.fail_cnt + 1 END, ";
		       sql += "      l.unlock_at = CASE WHEN l.unlock_at <= SYSTIMESTAMP THEN NULL ";
		       sql += "                         WHEN l.fail_cnt + 1 >= " + MAX_FAIL + " THEN SYSTIMESTAMP + INTERVAL '15' MINUTE ";
		       sql += "                         ELSE l.unlock_at END ";
		       sql += " WHEN NOT MATCHED THEN INSERT (path, id_key, fail_cnt, unlock_at) VALUES (s.path, s.id_key, 1, NULL) ";
		try {
			JdbcUtil.update(conn, sql, path, idKey);
		} catch (SQLException e) {
			if (JdbcUtil.isUniqueViolation(e)) {
				JdbcUtil.update(conn, sql, path, idKey);   // 동시에 첫 실패가 들어온 경우 한 번 더
			} else {
				throw e;
			}
		}
	}

	@Override
	public void reset(Connection conn, String path, String idKey) throws SQLException {
		JdbcUtil.update(conn, "DELETE FROM login_lock WHERE path = ? AND id_key = ?", path, idKey);
	}

	@Override
	public boolean isSourceBlocked(Connection conn, String path, String ip) throws SQLException {
		String sql = "SELECT COUNT(*) FROM source_limit WHERE path = ? AND ip = ? AND blocked_until > SYSTIMESTAMP";
		return JdbcUtil.queryLong(conn, sql, path, ip) > 0;
	}

	/**
	 * 출처별 시도 횟수 +1 (1시간 구간). 한도를 넘으면 15분 제한을 건다.
	 * @return 한도를 넘었으면 true
	 */
	@Override
	public boolean increaseSource(Connection conn, String path, String ip, int limit) throws SQLException {
		String sql  = "MERGE INTO source_limit l ";
		       sql += "USING (SELECT ? AS path, ? AS ip FROM dual) s ";
		       sql += "   ON (l.path = s.path AND l.ip = s.ip) ";
		       sql += " WHEN MATCHED THEN UPDATE SET ";
		       sql += "      l.cnt          = CASE WHEN l.window_start <= SYSTIMESTAMP - INTERVAL '1' HOUR THEN 1 ELSE l.cnt + 1 END, ";
		       sql += "      l.window_start = CASE WHEN l.window_start <= SYSTIMESTAMP - INTERVAL '1' HOUR THEN SYSTIMESTAMP ELSE l.window_start END ";
		       sql += " WHEN NOT MATCHED THEN INSERT (path, ip, cnt, window_start) VALUES (s.path, s.ip, 1, SYSTIMESTAMP) ";
		try {
			JdbcUtil.update(conn, sql, path, ip);
		} catch (SQLException e) {
			if (JdbcUtil.isUniqueViolation(e)) {
				JdbcUtil.update(conn, sql, path, ip);
			} else {
				throw e;
			}
		}

		String block  = "UPDATE source_limit SET blocked_until = SYSTIMESTAMP + INTERVAL '15' MINUTE ";
		       block += " WHERE path = ? AND ip = ? AND cnt > ? ";
		return JdbcUtil.update(conn, block, path, ip, limit) > 0;
	}

	@Override
	public int deleteExpiredLocks(Connection conn) throws SQLException {
		return JdbcUtil.update(conn, "DELETE FROM login_lock WHERE unlock_at < SYSTIMESTAMP");
	}
}
