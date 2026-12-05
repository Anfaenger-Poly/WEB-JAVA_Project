package kr.ac.kopo.member.service;

import java.util.List;
import java.util.Objects;

import kr.ac.kopo.common.dao.AuditDAO;
import kr.ac.kopo.common.dao.AuditDAOImpl;
import kr.ac.kopo.common.dao.LockDAO;
import kr.ac.kopo.common.dao.LockDAOImpl;
import kr.ac.kopo.member.dao.MemberDAO;
import kr.ac.kopo.member.dao.MemberDAOImpl;
import kr.ac.kopo.member.vo.LoginUser;
import kr.ac.kopo.member.vo.MemberVO;
import kr.ac.kopo.pwdinquiry.dao.PwdInquiryDAO;
import kr.ac.kopo.pwdinquiry.dao.PwdInquiryDAOImpl;
import kr.ac.kopo.util.JdbcUtil;
import kr.ac.kopo.util.PasswordUtil;
import kr.ac.kopo.util.SecurityQuestions;
import kr.ac.kopo.util.ServiceException;
import kr.ac.kopo.util.TextUtil;
import kr.ac.kopo.util.TransactionManager;
import kr.ac.kopo.wordbook.dao.WordbookDAO;
import kr.ac.kopo.wordbook.dao.WordbookDAOImpl;

public class MemberServiceImpl implements MemberService {

	/** 로그인 실패 안내 : 어느 값이 틀렸는지, 잠금 중인지 구분하지 않음 (USER-002, SYS-003) */
	public static final String LOGIN_FAIL = "아이디 또는 비밀번호가 올바르지 않습니다. 연속으로 실패하면 15분 동안 로그인이 제한됩니다.";

	/** 존재하지 않는 아이디도 해시 계산 시간을 비슷하게 맞추기 위한 값 */
	private static final String DUMMY_HASH = PasswordUtil.hash("dummy-password");

	private MemberDAO memberDao;
	private LockDAO lockDao;
	private PwdInquiryDAO pwdDao;
	private WordbookDAO wordbookDao;
	private AuditDAO auditDao;

	public MemberServiceImpl() {
		memberDao = new MemberDAOImpl();
		lockDao = new LockDAOImpl();
		pwdDao = new PwdInquiryDAOImpl();
		wordbookDao = new WordbookDAOImpl();
		auditDao = new AuditDAOImpl();
	}

	// ------------------------------------------------------------------
	// F-03 회원가입
	// ------------------------------------------------------------------
	@Override
	public void join(String id, String pwd, String pwd2, String name, String email, int question, String answer) {
		String i = TextUtil.trim(id);
		if (TextUtil.isBlank(i) || TextUtil.isBlank(pwd) || TextUtil.isBlank(pwd2) || TextUtil.isBlank(name)
				|| TextUtil.isBlank(email) || TextUtil.isBlank(answer)) {
			throw new ServiceException("모든 항목을 입력해 주세요.");
		}
		if (!TextUtil.isValidUserId(i)) {
			throw new ServiceException("아이디는 영문·숫자·밑줄 4~20자로 입력해 주세요.");
		}
		checkNewPassword(pwd, pwd2);
		String n = checkName(name);
		String e = checkEmail(email);
		if (!SecurityQuestions.isValid(question)) {
			throw new ServiceException("보안 질문을 선택해 주세요.");
		}

		MemberVO m = new MemberVO();
		m.setId(i);
		m.setPasswordHash(PasswordUtil.hash(pwd));
		m.setName(n);
		m.setEmail(e);
		m.setSecQuestion(question);
		m.setSecAnswerHash(PasswordUtil.hash(PasswordUtil.normalizeAnswer(answer)));
		try {
			TransactionManager.executeVoid(conn -> {
				if (memberDao.existsId(conn, i)) {
					throw new ServiceException("이미 사용 중인 아이디입니다.");
				}
				memberDao.insert(conn, m);
			});
		} catch (RuntimeException ex) {
			if (JdbcUtil.isUniqueViolation(ex)) {
				throw new ServiceException("이미 사용 중인 아이디입니다.");
			}
			throw ex;
		}
	}

	// ------------------------------------------------------------------
	// F-04 로그인
	// ------------------------------------------------------------------
	@Override
	public LoginResult login(String id, String pwd, String ip) {
		if (TextUtil.isBlank(id) || TextUtil.isBlank(pwd)) {
			return LoginResult.fail("아이디와 비밀번호를 입력해 주세요.");
		}
		String key = TextUtil.idKey(id);

		return TransactionManager.execute(conn -> {
			// 잠금 중이면 비밀번호를 검증하지 않고 같은 안내
			if (lockDao.isSourceBlocked(conn, "FAIL", ip) || lockDao.isLocked(conn, "LOGIN", key)) {
				return LoginResult.fail(LOGIN_FAIL);
			}

			MemberVO m = memberDao.findById(conn, key);
			boolean normal = false;
			boolean temp = false;
			if (m == null) {
				PasswordUtil.matches(pwd, DUMMY_HASH);
			} else {
				normal = PasswordUtil.matches(pwd, m.getPasswordHash());
				if (!normal && m.isTempValid()) {
					temp = PasswordUtil.matches(pwd, m.getTempPwdHash());
				}
			}

			if (!normal && !temp) {
				lockDao.recordFailure(conn, "LOGIN", key);
				lockDao.increaseSource(conn, "FAIL", ip, 20);
				return LoginResult.fail(LOGIN_FAIL);
			}

			// 검증하는 동안 임시 비밀번호 발급·비밀번호 변경이 끼어들었으면 다시 로그인
			if (memberDao.findCredVer(conn, m.getMemberNo()) != m.getCredVer()) {
				return LoginResult.fail("로그인 정보가 방금 바뀌었습니다. 다시 로그인해 주세요.");
			}
			lockDao.reset(conn, "LOGIN", key);

			LoginUser user = new LoginUser();
			user.setMemberNo(m.getMemberNo());
			user.setId(m.getId());
			user.setName(m.getName());
			user.setRole(m.getRole());
			user.setSessionVer(m.getSessionVer());
			user.setTempMode(temp);
			user.setTempIssueNo(temp ? m.getTempIssueNo() : null);
			user.setNeedSecQuestion(m.getSecQuestion() == null);
			return LoginResult.success(user);
		});
	}

	/** 매 요청마다 세션이 아직 유효한지 확인 (탈퇴·비밀번호 변경·임시 비밀번호 재발급·만료) */
	@Override
	public boolean isSessionValid(LoginUser user) {
		MemberVO m = TransactionManager.execute(conn -> memberDao.findByNo(conn, user.getMemberNo()));
		if (m == null || m.getSessionVer() != user.getSessionVer()) {
			return false;
		}
		if (user.isTempMode()) {
			return m.isTempValid() && Objects.equals(m.getTempIssueNo(), user.getTempIssueNo());
		}
		return true;
	}

	@Override
	public MemberVO getMember(long memberNo) {
		MemberVO m = TransactionManager.execute(conn -> memberDao.findByNo(conn, memberNo));
		if (m == null) {
			throw new ServiceException("존재하지 않는 회원입니다.");
		}
		return m;
	}

	// ------------------------------------------------------------------
	// F-06 회원 정보 수정
	// ------------------------------------------------------------------
	/**
	 * @return 비밀번호가 바뀌었으면 true (컨트롤러가 세션 ID 를 새로 발급)
	 */
	@Override
	public boolean updateProfile(LoginUser user, String currentPwd, String newPwd, String newPwd2,
			String name, String email, int question, String answer) {
		if (TextUtil.isBlank(currentPwd)) {
			throw new ServiceException("현재 비밀번호를 입력해 주세요.");
		}
		String n = checkName(name);
		String e = checkEmail(email);
		boolean changePwd = !TextUtil.isBlank(newPwd) || !TextUtil.isBlank(newPwd2);
		if (changePwd) {
			checkNewPassword(newPwd, newPwd2);
		}

		return TransactionManager.execute(conn -> {
			MemberVO m = memberDao.lockByNo(conn, user.getMemberNo());
			if (m == null || !PasswordUtil.matches(currentPwd, m.getPasswordHash())) {
				throw new ServiceException("현재 비밀번호가 올바르지 않습니다.");
			}

			// 보안 질문 : 한 번 등록하면 비워 둘 수 없음. 질문을 바꾸거나 처음 등록할 때는 답 필수
			Integer q = m.getSecQuestion();
			String ansHash = m.getSecAnswerHash();
			boolean answerChanged = false;
			if (question > 0) {
				if (!SecurityQuestions.isValid(question)) {
					throw new ServiceException("보안 질문을 다시 선택해 주세요.");
				}
				boolean questionChanged = q == null || q != question;
				if (questionChanged && TextUtil.isBlank(answer)) {
					throw new ServiceException("보안 질문의 답을 입력해 주세요.");
				}
				if (!TextUtil.isBlank(answer)) {
					String norm = PasswordUtil.normalizeAnswer(answer);
					answerChanged = ansHash == null || !PasswordUtil.matches(norm, ansHash);
					if (answerChanged) {
						ansHash = PasswordUtil.hash(norm);
					}
				}
				answerChanged = answerChanged || questionChanged;
				q = question;
			} else if (q != null) {
				throw new ServiceException("등록한 보안 질문은 비워 둘 수 없습니다.");
			}

			boolean identityChanged = answerChanged || !n.equals(m.getName()) || !e.equals(m.getEmail());
			if (identityChanged) {
				memberDao.updateIdentity(conn, m.getMemberNo(), n, e, q, ansHash);
				// 현재 임시 자격증명·표시용 값 폐기, 이전 버전의 비밀번호 문의 무효화
				memberDao.clearTemp(conn, m.getMemberNo());
				pwdDao.clearDisplayOfMember(conn, m.getMemberNo());
				pwdDao.invalidateActive(conn, m.getMemberNo(), "가입 정보가 변경되어 문의가 무효 처리되었습니다.");
			}

			if (changePwd) {
				if (memberDao.updatePassword(conn, m.getMemberNo(), m.getCredVer(), PasswordUtil.hash(newPwd)) == 0) {
					throw new ServiceException("그 사이 로그인 정보가 바뀌었습니다. 다시 시도해 주세요.");
				}
				pwdDao.clearDisplayOfMember(conn, m.getMemberNo());
				pwdDao.invalidateActive(conn, m.getMemberNo(), "비밀번호가 변경되어 문의가 무효 처리되었습니다.");
				user.setSessionVer(m.getSessionVer() + 1);
			}
			user.setName(n);
			user.setNeedSecQuestion(q == null);
			return changePwd;
		});
	}

	// ------------------------------------------------------------------
	// 임시 비밀번호 세션의 강제 변경 (USER-002, USER-004)
	// ------------------------------------------------------------------
	@Override
	public void changePasswordFromTemp(LoginUser user, String tempPwd, String newPwd, String newPwd2) {
		if (!user.isTempMode()) {
			throw new ServiceException("임시 비밀번호로 로그인한 경우에만 사용할 수 있습니다.");
		}
		if (TextUtil.isBlank(tempPwd)) {
			throw new ServiceException("현재(임시) 비밀번호를 입력해 주세요.");
		}
		checkNewPassword(newPwd, newPwd2);

		TransactionManager.executeVoid(conn -> {
			MemberVO m = memberDao.lockByNo(conn, user.getMemberNo());
			if (m == null || !m.isTempValid() || !Objects.equals(m.getTempIssueNo(), user.getTempIssueNo())) {
				throw new ServiceException("임시 비밀번호가 만료되었거나 폐기되었습니다. 다시 로그인해 주세요.");
			}
			if (!PasswordUtil.matches(tempPwd, m.getTempPwdHash())) {
				throw new ServiceException("현재(임시) 비밀번호가 올바르지 않습니다.");
			}
			int updated = memberDao.updatePasswordFromTemp(conn, m.getMemberNo(), m.getCredVer(),
					user.getTempIssueNo(), PasswordUtil.hash(newPwd));
			if (updated == 0) {
				throw new ServiceException("임시 비밀번호가 만료되었거나 로그인 정보가 바뀌었습니다. 다시 로그인해 주세요.");
			}
			pwdDao.clearDisplayOfMember(conn, m.getMemberNo());
			pwdDao.invalidateActive(conn, m.getMemberNo(), "비밀번호가 변경되어 문의가 무효 처리되었습니다.");

			user.setSessionVer(m.getSessionVer() + 1);
			user.setTempMode(false);
			user.setTempIssueNo(null);
		});
	}

	// ------------------------------------------------------------------
	// F-07 회원 탈퇴
	// ------------------------------------------------------------------
	@Override
	public void withdraw(LoginUser user, String pwd) {
		TransactionManager.executeVoid(conn -> {
			MemberVO m = memberDao.lockByNo(conn, user.getMemberNo());
			if (m == null || !PasswordUtil.matches(pwd, m.getPasswordHash())) {
				throw new ServiceException("비밀번호가 올바르지 않습니다.");
			}
			memberDao.delete(conn, m.getMemberNo());
		});
	}

	// ------------------------------------------------------------------
	// 관리자 : F-25 ~ F-27
	// ------------------------------------------------------------------
	@Override
	public List<MemberVO> searchMembers(String keyword) {
		String kw = TextUtil.trimToNull(keyword);
		return TransactionManager.execute(conn -> memberDao.search(conn, kw));
	}

	@Override
	public MemberVO getMemberDetail(long memberNo) {
		return TransactionManager.execute(conn -> {
			MemberVO m = memberDao.findByNo(conn, memberNo);
			if (m == null) {
				throw new ServiceException("존재하지 않는 회원입니다.");
			}
			m.setBookCount(wordbookDao.countByMember(conn, memberNo));
			return m;
		});
	}

	@Override
	public void forceDelete(String adminId, long memberNo) {
		TransactionManager.executeVoid(conn -> {
			MemberVO m = memberDao.lockByNo(conn, memberNo);
			if (m == null) {
				throw new ServiceException("이미 탈퇴했거나 존재하지 않는 회원입니다.");
			}
			if (m.isAdmin() || memberDao.deleteUserOnly(conn, memberNo) == 0) {
				throw new ServiceException("관리자 계정은 강제 탈퇴할 수 없습니다.");
			}
			auditDao.insert(conn, adminId, "MEMBER_FORCE_DELETE", "member#" + memberNo + " " + m.getId(), "강제 탈퇴");
		});
	}

	// ------------------------------------------------------------------

	private void checkNewPassword(String pwd, String pwd2) {
		if (TextUtil.isBlank(pwd) || pwd.length() < 8 || pwd.length() > 50) {
			throw new ServiceException("비밀번호는 8~50자로 입력해 주세요.");
		}
		if (!pwd.equals(pwd2)) {
			throw new ServiceException("비밀번호 확인이 일치하지 않습니다.");
		}
	}

	private String checkName(String name) {
		String n = TextUtil.nfc(TextUtil.trim(name));
		if (TextUtil.isBlank(n) || n.length() > 50) {
			throw new ServiceException("이름을 50자 이하로 입력해 주세요.");
		}
		return n;
	}

	private String checkEmail(String email) {
		String e = TextUtil.trim(email);
		if (TextUtil.isBlank(e)) {
			throw new ServiceException("이메일을 입력해 주세요.");
		}
		if (!TextUtil.isEmail(e)) {
			throw new ServiceException("이메일 형식이 올바르지 않습니다.");
		}
		return e;
	}
}
