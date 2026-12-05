package kr.ac.kopo.pwdinquiry.service;

import java.util.List;
import java.util.Objects;

import kr.ac.kopo.common.dao.AuditDAO;
import kr.ac.kopo.common.dao.AuditDAOImpl;
import kr.ac.kopo.common.dao.LockDAO;
import kr.ac.kopo.common.dao.LockDAOImpl;
import kr.ac.kopo.member.dao.MemberDAO;
import kr.ac.kopo.member.dao.MemberDAOImpl;
import kr.ac.kopo.member.vo.MemberVO;
import kr.ac.kopo.pwdinquiry.dao.PwdInquiryDAO;
import kr.ac.kopo.pwdinquiry.dao.PwdInquiryDAOImpl;
import kr.ac.kopo.pwdinquiry.vo.PwdInquiryVO;
import kr.ac.kopo.util.CryptoUtil;
import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.util.PasswordUtil;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.util.TransactionManager;

/**
 * 비밀번호 문의 (USER-006, ADMIN-004, DATA-007)
 *
 *  접수 : 입력값이 모두 맞는 일반 회원이고 진행 중 문의가 없을 때만 저장.
 *         결과 화면은 항상 같은 안내 + 같은 형식의 조회용 문의번호 (가입·접수 여부 비노출)
 *  조회 : 아이디·이름·문의번호가 맞고 처리가 시작된 문의만 공개. 성공하면 보기 권한(세션, 10분) 부여
 *  보기 : 보기 권한 + 발급 번호 + 본인확인 정보 버전 + 만료 확인 후 단 한 번 복호화해 보여 주고 삭제
 */
public class PwdInquiryServiceImpl implements PwdInquiryService {

	public static final String LOOKUP_FAIL = "일치하는 문의가 없거나 아직 처리가 시작되지 않았습니다.";
	private static final int LOOKUP_NO_LENGTH = 12;

	private PwdInquiryDAO pwdDao;
	private MemberDAO memberDao;
	private LockDAO lockDao;
	private AuditDAO auditDao;

	public PwdInquiryServiceImpl() {
		pwdDao = new PwdInquiryDAOImpl();
		memberDao = new MemberDAOImpl();
		lockDao = new LockDAOImpl();
		auditDao = new AuditDAOImpl();
	}

	// ------------------------------------------------------------------
	// 회원(비로그인) 쪽
	// ------------------------------------------------------------------

	/** @return 화면에 한 번만 보여 줄 조회용 문의번호 (저장하지 않은 경우에도 같은 형식) */
	@Override
	public String submit(String id, String name, String email, int question, String answer, String ip) {
		if (TextUtil.isBlank(id) || TextUtil.isBlank(name) || TextUtil.isBlank(email) || question <= 0 || TextUtil.isBlank(answer)) {
			throw new ServiceException("아이디, 이름, 이메일, 보안 질문과 답을 모두 입력해 주세요.");
		}
		String lookupNo = PasswordUtil.randomToken(LOOKUP_NO_LENGTH);
		String key = TextUtil.idKey(id);
		String n = TextUtil.nfc(name.trim());
		String e = email.trim();

		TransactionManager.executeVoid(conn -> {
			// 출처(IP)별 접수 한도 : 1시간 10회 초과면 저장하지 않음
			boolean overLimit = lockDao.isSourceBlocked(conn, "SUBMIT", ip);
			overLimit = lockDao.increaseSource(conn, "SUBMIT", ip, 10) || overLimit;
			if (overLimit || lockDao.isLocked(conn, "SUBMIT", key)) {
				return;
			}

			MemberVO m = memberDao.findById(conn, key);
			boolean ok = m != null && !m.isAdmin()
					&& m.getSecQuestion() != null && m.getSecQuestion() == question
					&& n.equals(m.getName())
					&& e.equalsIgnoreCase(m.getEmail())
					&& PasswordUtil.matches(PasswordUtil.normalizeAnswer(answer), m.getSecAnswerHash());
			if (!ok) {
				lockDao.recordFailure(conn, "SUBMIT", key);
				return;
			}
			lockDao.reset(conn, "SUBMIT", key);
			if (pwdDao.hasActive(conn, m.getMemberNo())) {
				return;
			}

			PwdInquiryVO v = new PwdInquiryVO();
			v.setMemberNo(m.getMemberNo());
			v.setId(m.getId());
			v.setIdentityVer(m.getIdentityVer());
			v.setInputName(n);
			v.setInputEmail(e);
			try {
				pwdDao.insert(conn, v, PasswordUtil.sha256(lookupNo));
			} catch (java.sql.SQLException ex) {
				if (!JdbcUtil.isUniqueViolation(ex)) {     // 동시에 접수된 경우는 조용히 무시
					throw ex;
				}
			}
		});
		return lookupNo;
	}

	/** @return 공개할 수 있는 문의 (없으면 null -> 같은 안내) */
	@Override
	public PwdInquiryVO lookup(String id, String name, String lookupNo, String ip) {
		if (TextUtil.isBlank(id) || TextUtil.isBlank(name) || TextUtil.isBlank(lookupNo)) {
			throw new ServiceException("아이디, 이름, 문의번호를 모두 입력해 주세요.");
		}
		String key = TextUtil.idKey(id);
		String n = TextUtil.nfc(name.trim());

		return TransactionManager.execute(conn -> {
			if (lockDao.isSourceBlocked(conn, "FAIL", ip) || lockDao.isLocked(conn, "LOOKUP", key)) {
				return null;
			}
			PwdInquiryVO v = pwdDao.findForLookup(conn, key, n, PasswordUtil.sha256(lookupNo.trim()));
			boolean visible = v != null && !"RECEIVED".equals(v.getStatus()) && !v.isAnswerExpired();
			if (!visible) {
				lockDao.recordFailure(conn, "LOOKUP", key);
				lockDao.increaseSource(conn, "FAIL", ip, 20);
				return null;
			}
			lockDao.reset(conn, "LOOKUP", key);
			return v;
		});
	}

	/**
	 * 임시 비밀번호 1회 공개
	 * @return 임시 비밀번호 (볼 수 없으면 null)
	 */
	@Override
	public String revealTemp(long pinqNo) {
		return TransactionManager.execute(conn -> {
			PwdInquiryVO v = pwdDao.lockByNo(conn, pinqNo);
			if (v == null || !v.isCanViewTemp() || v.getIssueNo() == null) {
				return null;
			}
			MemberVO m = memberDao.findByNo(conn, v.getMemberNo());
			boolean current = m != null
					&& Objects.equals(v.getIssueNo(), m.getTempIssueNo())
					&& v.getIdentityVer() == m.getIdentityVer()
					&& m.isTempValid();
			if (!current) {
				return null;
			}
			String plain = CryptoUtil.decrypt(v.getTempPwdEnc());
			if (plain == null || pwdDao.markViewed(conn, pinqNo) == 0) {
				return null;
			}
			return plain;
		});
	}

	// ------------------------------------------------------------------
	// 관리자 쪽 (F-28)
	// ------------------------------------------------------------------

	@Override
	public List<PwdInquiryVO> getList(String status, String idKeyword) {
		String s = TextUtil.trimToNull(status);
		String kw = TextUtil.trimToNull(idKeyword);
		return TransactionManager.execute(conn -> pwdDao.findAll(conn, s, kw));
	}

	/** 상세 : 입력값이 현재 가입 정보와 아직 일치하는지만 표시 (답·비밀번호·문의번호는 표시 안 함) */
	@Override
	public PwdInquiryVO getDetail(long pinqNo) {
		return TransactionManager.execute(conn -> {
			PwdInquiryVO v = pwdDao.findByNo(conn, pinqNo);
			if (v == null) {
				throw new ServiceException("존재하지 않는 문의입니다.");
			}
			MemberVO m = memberDao.findByNo(conn, v.getMemberNo());
			v.setStillMatches(m != null && !m.isAdmin()
					&& m.getIdentityVer() == v.getIdentityVer()
					&& m.getName().equals(v.getInputName())
					&& m.getEmail().equalsIgnoreCase(v.getInputEmail()));
			v.setTempPwdEnc(null);
			return v;
		});
	}

	@Override
	public void startProcessing(long pinqNo, String adminId) {
		TransactionManager.executeVoid(conn -> {
			if (pwdDao.startProcessing(conn, pinqNo, adminId) == 0) {
				throw new ServiceException("'접수' 상태인 문의만 처리를 시작할 수 있습니다.");
			}
		});
	}

	/** 임시 비밀번호 발급 + 문의 완료 + 감사 기록을 한 번에 */
	@Override
	public void issueTempPassword(long pinqNo, String adminId) {
		TransactionManager.executeVoid(conn -> {
			PwdInquiryVO v = pwdDao.lockByNo(conn, pinqNo);
			if (v == null || !"PROCESSING".equals(v.getStatus())) {
				throw new ServiceException("'처리 중' 상태인 문의만 발급할 수 있습니다. (이미 처리되었거나 무효화된 문의)");
			}
			MemberVO m = memberDao.lockByNo(conn, v.getMemberNo());
			if (m == null || m.isAdmin()) {
				throw new ServiceException("대상 회원이 없거나 관리자 계정입니다.");
			}
			if (m.getIdentityVer() != v.getIdentityVer()) {
				throw new ServiceException("접수 뒤 가입 정보가 바뀌어 발급할 수 없습니다. 회원이 다시 접수해야 합니다.");
			}

			String temp = PasswordUtil.randomToken(10);
			long issueNo = JdbcUtil.nextVal(conn, "seq_temp_issue_no");

			pwdDao.clearDisplayOfMember(conn, m.getMemberNo());      // 이전 임시 비밀번호의 표시용 값 폐기
			if (memberDao.issueTemp(conn, m.getMemberNo(), v.getIdentityVer(), PasswordUtil.hash(temp), issueNo) == 0) {
				throw new ServiceException("대상 회원의 상태가 바뀌어 발급하지 못했습니다.");
			}
			String answer = "임시 비밀번호를 발급했습니다. '임시 비밀번호 보기'를 눌러 한 번만 확인할 수 있으며 1일 뒤 만료됩니다. "
					+ "기존 비밀번호도 계속 사용할 수 있습니다.";
			if (pwdDao.complete(conn, pinqNo, adminId, issueNo, CryptoUtil.encrypt(temp), answer) == 0) {
				throw new ServiceException("문의 상태가 바뀌어 발급하지 못했습니다.");
			}
			auditDao.insert(conn, adminId, "PWD_TEMP_ISSUE", "pwdInquiry#" + pinqNo + " member#" + m.getMemberNo() + " " + m.getId(), "임시 비밀번호 발급");
		});
	}

	@Override
	public void reject(long pinqNo, String adminId, String reason) {
		String r = TextUtil.trimToNull(reason);
		if (r == null) {
			throw new ServiceException("반려 사유를 입력해 주세요.");
		}
		TransactionManager.executeVoid(conn -> {
			PwdInquiryVO v = pwdDao.lockByNo(conn, pinqNo);
			if (v == null || pwdDao.reject(conn, pinqNo, adminId, TextUtil.limit(r, 1000)) == 0) {
				throw new ServiceException("'처리 중' 상태인 문의만 반려할 수 있습니다.");
			}
			auditDao.insert(conn, adminId, "PWD_INQUIRY_REJECT", "pwdInquiry#" + pinqNo + " " + v.getId(), "반려");
		});
	}
}
