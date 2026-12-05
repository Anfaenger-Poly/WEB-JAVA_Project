package kr.ac.kopo.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * PreparedStatement 3~5단계(바인딩, 실행, 결과 추출, 닫기)를 줄여 주는 도우미.
 * 모든 SQL 은 ? 매개변수로만 값을 전달한다 (SYS-003 : SQL 매개변수화).
 */
public class JdbcUtil {

	@FunctionalInterface
	public interface RowMapper<T> {
		T map(ResultSet rs) throws SQLException;
	}

	/** INSERT / UPDATE / DELETE : 변경된 행 수 반환 */
	public static int update(Connection conn, String sql, Object... params) throws SQLException {
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			bind(pstmt, params);
			return pstmt.executeUpdate();
		}
	}

	/** SELECT : 여러 행 */
	public static <T> List<T> queryList(Connection conn, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
		List<T> list = new ArrayList<>();
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			bind(pstmt, params);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					list.add(mapper.map(rs));
				}
			}
		}
		return list;
	}

	/** SELECT : 한 행 (없으면 null) */
	public static <T> T queryOne(Connection conn, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
		List<T> list = queryList(conn, sql, mapper, params);
		return list.isEmpty() ? null : list.get(0);
	}

	/** SELECT COUNT(*) 같은 숫자 하나 */
	public static long queryLong(Connection conn, String sql, Object... params) throws SQLException {
		Long v = queryOne(conn, sql, rs -> rs.getLong(1), params);
		return v == null ? 0 : v;
	}

	/** 시퀀스 다음 값 */
	public static long nextVal(Connection conn, String sequence) throws SQLException {
		return queryLong(conn, "SELECT " + sequence + ".NEXTVAL FROM dual");
	}

	private static void bind(PreparedStatement pstmt, Object... params) throws SQLException {
		for (int i = 0; i < params.length; i++) {
			Object p = params[i];
			if (p == null) {
				pstmt.setNull(i + 1, Types.VARCHAR);
			} else if (p instanceof Integer v) {
				pstmt.setInt(i + 1, v);
			} else if (p instanceof Long v) {
				pstmt.setLong(i + 1, v);
			} else if (p instanceof Timestamp v) {
				pstmt.setTimestamp(i + 1, v);
			} else {
				pstmt.setString(i + 1, p.toString());
			}
		}
	}

	/** ORA-00001 (unique 제약 위반) 여부 */
	public static boolean isUniqueViolation(Throwable e) {
		while (e != null) {
			if (e instanceof SQLException se && se.getErrorCode() == 1) {
				return true;
			}
			e = e.getCause();
		}
		return false;
	}
}
