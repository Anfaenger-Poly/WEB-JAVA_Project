package kr.ac.kopo.common.dao;

import java.sql.Connection;
import java.sql.SQLException;

public interface LockDAO {

	boolean isLocked(Connection conn, String path, String idKey) throws SQLException;

	void recordFailure(Connection conn, String path, String idKey) throws SQLException;

	void reset(Connection conn, String path, String idKey) throws SQLException;

	boolean isSourceBlocked(Connection conn, String path, String ip) throws SQLException;

	boolean increaseSource(Connection conn, String path, String ip, int limit) throws SQLException;

	int deleteExpiredLocks(Connection conn) throws SQLException;

}
