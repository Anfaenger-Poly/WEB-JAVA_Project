package kr.ac.kopo.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionFactory {

	public Connection getConnection() throws Exception {
		// 1단계 : 드라이버 로딩
		Class.forName("oracle.jdbc.driver.OracleDriver");

		// 2단계 : DB 접속 후 Connection객체 얻기
		//   FREEPDB1(PDB) 의 cws 계정 : 서비스 이름으로 접속하므로 '//호스트:포트/서비스' 형식
		String url 		= "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
		String user 	= "cws";
		String password = "122333";

		return DriverManager.getConnection(url, user, password);
	}

}
