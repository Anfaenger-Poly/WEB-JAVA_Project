package kr.ac.kopo.common.dao;

import java.sql.Connection;
import java.sql.SQLException;

public interface AuditDAO {

	void insert(Connection conn, String adminId, String action, String target, String result) throws SQLException;

}
