package kr.ac.kopo.common.dao;

import java.sql.Connection;
import java.sql.SQLException;

import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.util.TextUtil;

/**
 * 감사 기록 (DATA-006) : 비밀번호/임시 비밀번호 값은 절대 넘기지 않는다
 */
public class AuditDAOImpl implements AuditDAO {

	@Override
	public void insert(Connection conn, String adminId, String action, String target, String result) throws SQLException {
		String sql  = "INSERT INTO audit_log(audit_no, admin_id, action, target, result) ";
		       sql += "VALUES (seq_audit_no.NEXTVAL, ?, ?, ?, ?) ";
		JdbcUtil.update(conn, sql, adminId, action, TextUtil.limit(target, 300), TextUtil.limit(result, 500));
	}
}
