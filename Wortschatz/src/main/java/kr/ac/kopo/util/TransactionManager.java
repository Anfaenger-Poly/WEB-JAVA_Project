package kr.ac.kopo.util;

import java.sql.Connection;

/**
 * 여러 DAO 호출을 "한 번의 처리(트랜잭션)"로 묶는 도우미.
 *
 *   Service 에서 Connection 을 하나 열고 -> 여러 DAO 메소드에 같은 conn 을 넘기고
 *   -> 모두 성공하면 commit, 하나라도 예외가 나면 rollback.
 *
 * 사용 예)
 *   return TransactionManager.execute(conn -> {
 *       wordDao.insert(conn, word);
 *       auditDao.insert(conn, ...);
 *       return wordNo;
 *   });
 */
public class TransactionManager {

	@FunctionalInterface
	public interface TxWork<T> {
		T run(Connection conn) throws Exception;
	}

	@FunctionalInterface
	public interface TxVoidWork {
		void run(Connection conn) throws Exception;
	}

	public static <T> T execute(TxWork<T> work) {
		Connection conn = null;
		try {
			conn = new ConnectionFactory().getConnection();
			conn.setAutoCommit(false);

			T result = work.run(conn);

			conn.commit();
			return result;
		} catch (ServiceException e) {
			rollback(conn);
			throw e;
		} catch (Exception e) {
			rollback(conn);
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn);
		}
	}

	public static void executeVoid(TxVoidWork work) {
		execute(conn -> {
			work.run(conn);
			return null;
		});
	}

	private static void rollback(Connection conn) {
		if (conn != null) {
			try {
				conn.rollback();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
}
