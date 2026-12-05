-- =====================================================================
--  Wortschatz (독일어 단어장) 스키마  -  Oracle (FREEPDB1 의 cws 계정 기준)
--  실행 순서 : 01_schema.sql -> 02_seed.sql
--  관련 요구사항 : DATA-001 ~ DATA-007
--  글자를 입력받는 컬럼은 VARCHAR2(n CHAR) : 입력 검사(글자 수)와 같은 기준
-- =====================================================================

-- 재실행용 정리
BEGIN
  FOR t IN (SELECT table_name FROM user_tables WHERE table_name IN
    ('WRONG_WORD','TEST_QUESTION','TEST','WORDBOOK_WORD','WORDBOOK','INQUIRY',
     'PWD_INQUIRY','LOGIN_LOCK','SOURCE_LIMIT','AUDIT_LOG','WORD','MEMBER')) LOOP
    EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS PURGE';
  END LOOP;
  FOR s IN (SELECT sequence_name FROM user_sequences WHERE sequence_name IN
    ('SEQ_MEMBER_NO','SEQ_WORD_NO','SEQ_BOOK_NO','SEQ_TEST_NO','SEQ_INQ_NO',
     'SEQ_PWD_INQ_NO','SEQ_AUDIT_NO','SEQ_TEMP_ISSUE_NO')) LOOP
    EXECUTE IMMEDIATE 'DROP SEQUENCE ' || s.sequence_name;
  END LOOP;
END;
/

CREATE SEQUENCE seq_member_no;
CREATE SEQUENCE seq_word_no;
CREATE SEQUENCE seq_book_no;
CREATE SEQUENCE seq_test_no;
CREATE SEQUENCE seq_inq_no;
CREATE SEQUENCE seq_pwd_inq_no;
CREATE SEQUENCE seq_audit_no;
CREATE SEQUENCE seq_temp_issue_no;

-- ---------------------------------------------------------------------
-- DATA-001 회원
--   identity_ver : 본인확인 정보 버전 (이름/이메일/보안질문/답 변경 시 +1)
--   cred_ver     : 자격증명 버전 (비밀번호 변경, 임시 비밀번호 발급 시 +1)
--   session_ver  : 세션 버전 (비밀번호 변경 시 +1 -> 다른 로그인 세션 무효화)
--   temp_*       : 임시 비밀번호(병행 자격증명)
-- ---------------------------------------------------------------------
CREATE TABLE member (
  member_no        NUMBER          PRIMARY KEY,
  id               VARCHAR2(30)    NOT NULL,
  password_hash    VARCHAR2(200)   NOT NULL,
  name             VARCHAR2(50 CHAR) NOT NULL,
  email            VARCHAR2(100)   NOT NULL,
  sec_question     NUMBER(2),
  sec_answer_hash  VARCHAR2(200),
  role             VARCHAR2(10)    DEFAULT 'USER' NOT NULL,
  identity_ver     NUMBER          DEFAULT 1 NOT NULL,
  cred_ver         NUMBER          DEFAULT 1 NOT NULL,
  session_ver      NUMBER          DEFAULT 1 NOT NULL,
  temp_pwd_hash    VARCHAR2(200),
  temp_pwd_expire  TIMESTAMP,
  temp_issue_no    NUMBER,
  reg_date         DATE            DEFAULT SYSDATE NOT NULL,
  CONSTRAINT uq_member_id UNIQUE (id),
  CONSTRAINT ck_member_role CHECK (role IN ('USER','ADMIN'))
);

-- ---------------------------------------------------------------------
-- DATA-002 공용 단어 (word 는 trim + NFC 정규화된 값으로 저장, 대소문자 구분)
-- ---------------------------------------------------------------------
CREATE TABLE word (
  word_no    NUMBER          PRIMARY KEY,
  word       VARCHAR2(100 CHAR) NOT NULL,
  pos        VARCHAR2(20)    DEFAULT '미지정' NOT NULL,
  meaning    VARCHAR2(500 CHAR) NOT NULL,
  grammar    VARCHAR2(300 CHAR),
  example    VARCHAR2(1000 CHAR),
  reg_date   DATE            DEFAULT SYSDATE NOT NULL,
  CONSTRAINT uq_word UNIQUE (word, pos),
  CONSTRAINT ck_word_pos CHECK (pos IN ('명사','동사','형용사','부사','기타','미지정'))
);

-- ---------------------------------------------------------------------
-- DATA-003 단어집 / 단어집 항목
-- ---------------------------------------------------------------------
CREATE TABLE wordbook (
  book_no        NUMBER          PRIMARY KEY,
  member_no      NUMBER          NOT NULL REFERENCES member(member_no) ON DELETE CASCADE,
  name           VARCHAR2(100 CHAR) NOT NULL,
  description    VARCHAR2(500 CHAR),
  is_public      CHAR(1)         DEFAULT 'N' NOT NULL,
  public_at      TIMESTAMP,
  src_book_name  VARCHAR2(100 CHAR),
  src_owner_id   VARCHAR2(30),
  reg_date       DATE            DEFAULT SYSDATE NOT NULL,
  CONSTRAINT ck_book_public CHECK (is_public IN ('Y','N'))
);
-- 같은 회원 안에서 이름 중복 불가 (앞뒤 공백 제거는 저장 시 처리, 대소문자 무시)
CREATE UNIQUE INDEX ux_wordbook_name ON wordbook (member_no, LOWER(name));

CREATE TABLE wordbook_word (
  book_no    NUMBER   NOT NULL REFERENCES wordbook(book_no) ON DELETE CASCADE,
  word_no    NUMBER   NOT NULL REFERENCES word(word_no) ON DELETE CASCADE,
  added_at   DATE     DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_wordbook_word PRIMARY KEY (book_no, word_no)
);

-- ---------------------------------------------------------------------
-- DATA-004 시험 / 시험 문항 / 오답 목록
-- ---------------------------------------------------------------------
CREATE TABLE test (
  test_no      NUMBER          PRIMARY KEY,
  member_no    NUMBER          NOT NULL REFERENCES member(member_no) ON DELETE CASCADE,
  book_no      NUMBER          REFERENCES wordbook(book_no) ON DELETE SET NULL,
  book_name    VARCHAR2(100 CHAR) NOT NULL,
  test_type    VARCHAR2(10)    NOT NULL,
  status       VARCHAR2(15)    DEFAULT 'IN_PROGRESS' NOT NULL,
  end_reason   VARCHAR2(15),
  q_count      NUMBER          NOT NULL,
  correct_cnt  NUMBER,
  start_at     TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
  submit_at    TIMESTAMP,
  CONSTRAINT ck_test_type   CHECK (test_type IN ('NORMAL','WRONG')),
  CONSTRAINT ck_test_status CHECK (status IN ('IN_PROGRESS','SUBMITTED','ENDED')),
  CONSTRAINT ck_test_reason CHECK (end_reason IS NULL OR end_reason IN ('EXPIRED','REPLACED','BOOK_DELETED'))
);
-- 한 단어집에는 진행 중 시도 1개만
CREATE UNIQUE INDEX ux_test_in_progress ON test (CASE WHEN status = 'IN_PROGRESS' THEN book_no END);

CREATE TABLE test_question (
  test_no       NUMBER          NOT NULL REFERENCES test(test_no) ON DELETE CASCADE,
  q_no          NUMBER          NOT NULL,
  word_no       NUMBER,                       -- 출제 원본 단어 번호 (FK 없음: 단어가 삭제돼도 기록 보존)
  direction     VARCHAR2(10)    NOT NULL,     -- DE_TO_KO / KO_TO_DE
  question      VARCHAR2(500 CHAR) NOT NULL,
  choice1       VARCHAR2(500 CHAR) NOT NULL,
  choice2       VARCHAR2(500 CHAR) NOT NULL,
  choice3       VARCHAR2(500 CHAR) NOT NULL,
  choice4       VARCHAR2(500 CHAR) NOT NULL,
  answer_idx    NUMBER(1)       NOT NULL,
  selected_idx  NUMBER(1),
  is_correct    CHAR(1),
  CONSTRAINT pk_test_question PRIMARY KEY (test_no, q_no)
);

-- 오답 목록은 단어집 항목이 있을 때만 존재 (FK -> wordbook_word)
CREATE TABLE wrong_word (
  book_no        NUMBER   NOT NULL,
  word_no        NUMBER   NOT NULL,
  wrong_cnt      NUMBER   DEFAULT 1 NOT NULL,
  last_wrong_at  DATE     DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_wrong_word PRIMARY KEY (book_no, word_no),
  CONSTRAINT fk_wrong_item FOREIGN KEY (book_no, word_no)
      REFERENCES wordbook_word(book_no, word_no) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- DATA-005 단어 추가 문의
-- ---------------------------------------------------------------------
CREATE TABLE inquiry (
  inq_no        NUMBER          PRIMARY KEY,
  member_no     NUMBER          NOT NULL REFERENCES member(member_no) ON DELETE CASCADE,
  word          VARCHAR2(100 CHAR) NOT NULL,
  pos           VARCHAR2(20)    DEFAULT '미지정' NOT NULL,
  meaning       VARCHAR2(500 CHAR),
  reason        VARCHAR2(1000 CHAR),
  status        VARCHAR2(15)    DEFAULT 'RECEIVED' NOT NULL,
  answer        VARCHAR2(1000 CHAR),
  admin_id      VARCHAR2(30),
  word_no       NUMBER          REFERENCES word(word_no) ON DELETE SET NULL,
  reg_date      DATE            DEFAULT SYSDATE NOT NULL,
  processed_at  DATE,
  CONSTRAINT ck_inq_status CHECK (status IN ('RECEIVED','PROCESSING','DONE','REJECTED'))
);
-- 같은 회원 + 같은 단어(단어+품사)의 접수/처리 중 문의는 1건만
CREATE UNIQUE INDEX ux_inquiry_active ON inquiry (
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN member_no END,
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN word END,
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN pos END);

-- ---------------------------------------------------------------------
-- DATA-006 감사 기록
-- ---------------------------------------------------------------------
CREATE TABLE audit_log (
  audit_no   NUMBER          PRIMARY KEY,
  log_at     TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
  admin_id   VARCHAR2(30)    NOT NULL,
  action     VARCHAR2(50)    NOT NULL,
  target     VARCHAR2(300 CHAR),
  result     VARCHAR2(500 CHAR)
);

-- ---------------------------------------------------------------------
-- DATA-007 비밀번호 문의 / 잠금 카운터 / 출처별 카운터
-- ---------------------------------------------------------------------
CREATE TABLE pwd_inquiry (
  pinq_no        NUMBER          PRIMARY KEY,
  member_no      NUMBER          NOT NULL REFERENCES member(member_no) ON DELETE CASCADE,
  id             VARCHAR2(30)    NOT NULL,
  identity_ver   NUMBER          NOT NULL,
  issue_no       NUMBER,
  input_name     VARCHAR2(50 CHAR) NOT NULL,
  input_email    VARCHAR2(100)   NOT NULL,
  lookup_hash    VARCHAR2(100)   NOT NULL,
  status         VARCHAR2(15)    DEFAULT 'RECEIVED' NOT NULL,
  answer         VARCHAR2(1000 CHAR),
  temp_pwd_enc   VARCHAR2(500),           -- 표시용 임시 비밀번호(AES-GCM 암호문, 키는 DB 밖)
  temp_viewed    CHAR(1)         DEFAULT 'N' NOT NULL,
  admin_id       VARCHAR2(30),
  reg_date       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
  processed_at   TIMESTAMP,
  CONSTRAINT ck_pinq_status CHECK (status IN ('RECEIVED','PROCESSING','DONE','REJECTED'))
);
CREATE UNIQUE INDEX ux_pwd_inquiry_active ON pwd_inquiry (
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN member_no END);

-- 경로(LOGIN / LOOKUP / SUBMIT) + 아이디 키 별 연속 실패 횟수
CREATE TABLE login_lock (
  path        VARCHAR2(10)    NOT NULL,
  id_key      VARCHAR2(30 CHAR) NOT NULL,
  fail_cnt    NUMBER          DEFAULT 0 NOT NULL,
  unlock_at   TIMESTAMP,
  CONSTRAINT pk_login_lock PRIMARY KEY (path, id_key)
);

-- 경로(FAIL / SUBMIT) + IP 별 1시간 구간 시도 횟수
CREATE TABLE source_limit (
  path          VARCHAR2(10)    NOT NULL,
  ip            VARCHAR2(50)    NOT NULL,
  cnt           NUMBER          DEFAULT 0 NOT NULL,
  window_start  TIMESTAMP       NOT NULL,
  blocked_until TIMESTAMP,
  CONSTRAINT pk_source_limit PRIMARY KEY (path, ip)
);

COMMIT;
