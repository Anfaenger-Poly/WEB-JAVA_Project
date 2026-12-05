package kr.ac.kopo.framework;

import java.util.EnumSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.SessionTrackingMode;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import kr.ac.kopo.common.dao.LockDAO;
import kr.ac.kopo.common.dao.LockDAOImpl;
import kr.ac.kopo.member.dao.MemberDAO;
import kr.ac.kopo.member.dao.MemberDAOImpl;
import kr.ac.kopo.pwdinquiry.dao.PwdInquiryDAO;
import kr.ac.kopo.pwdinquiry.dao.PwdInquiryDAOImpl;
import kr.ac.kopo.test.dao.TestDAO;
import kr.ac.kopo.test.dao.TestDAOImpl;
import kr.ac.kopo.util.SecurityQuestions;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.util.TransactionManager;

/**
 * 서버가 켜져 있는 동안 10분마다 정리 작업을 수행
 *   - 2시간이 지난 진행 중 시험 -> 종료(만료)          (TEST-001)
 *   - 1일이 지난 임시 비밀번호와 표시용 값 삭제          (USER-006, DATA-007)
 *   - 처리 후 7일이 지난 비밀번호 문의 답변 폐기         (DATA-007)
 *   - 잠금 해제 시각이 지난 잠금 카운터 삭제             (DATA-007)
 * (만료 여부는 요청 때도 서버 시각으로 다시 판정하므로, 이 작업은 저장된 값을 치우는 역할)
 */
@WebListener
public class AppContextListener implements ServletContextListener {

	private ScheduledExecutorService scheduler;

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		// 세션 쿠키 보안 (SYS-003) : 세션 ID 는 쿠키로만, 자바스크립트에서 읽을 수 없게(HttpOnly)
		//   Secure 는 HTTPS 로 접속할 때만 쿠키를 보내므로 로컬(http://localhost) 실습 중에는 false.
		//   HTTPS 를 설정한 서버에 배포할 때 true 로 바꾼다.
		//   SameSite 는 META-INF/context.xml 의 CookieProcessor 에서 설정
		ServletContext ctx = sce.getServletContext();
		ctx.setSessionTrackingModes(EnumSet.of(SessionTrackingMode.COOKIE));
		ctx.getSessionCookieConfig().setHttpOnly(true);
		ctx.getSessionCookieConfig().setSecure(false);

		// 모든 JSP 에서 쓰는 선택 목록 (application 영역)
		sce.getServletContext().setAttribute("securityQuestions", SecurityQuestions.getAll());
		sce.getServletContext().setAttribute("posList", TextUtil.POS_LIST);

		scheduler = Executors.newSingleThreadScheduledExecutor();
		scheduler.scheduleWithFixedDelay(this::cleanUp, 1, 10, TimeUnit.MINUTES);
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		if (scheduler != null) {
			scheduler.shutdownNow();
		}
	}

	private void cleanUp() {
		TestDAO testDao = new TestDAOImpl();
		MemberDAO memberDao = new MemberDAOImpl();
		PwdInquiryDAO pwdDao = new PwdInquiryDAOImpl();
		LockDAO lockDao = new LockDAOImpl();
		try {
			TransactionManager.executeVoid(conn -> {
				testDao.expireAllOverdue(conn);
				memberDao.clearExpiredTemp(conn);
				pwdDao.clearExpiredDisplay(conn);
				pwdDao.discardOldAnswers(conn);
				lockDao.deleteExpiredLocks(conn);
			});
		} catch (Exception e) {
			System.out.println("[Wortschatz] 정리 작업 실패 : " + e.getMessage());
		}
	}
}
