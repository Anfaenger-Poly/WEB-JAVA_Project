-- =====================================================================
--  문자열 컬럼 길이 단위 변경 : BYTE -> CHAR
--  대상 : 이전의 01_schema.sql 로 이미 만든 DB (데이터는 그대로 유지)
--  새로 설치할 때는 실행하지 않아도 됨 (01_schema.sql 에 반영되어 있음)
--
--  입력 검사는 글자 수 기준인데 컬럼이 바이트 기준이면,
--  한글(글자당 3바이트)을 길게 입력할 때 ORA-12899 가 발생한다.
--
--  서버를 중지한 상태에서 앱과 같은 계정으로 실행. 여러 번 실행해도 된다.
-- =====================================================================

-- 함수 기반 인덱스가 걸린 컬럼(wordbook.name, inquiry.word)은 인덱스를 지운 뒤 변경
-- (처음부터 없다는 오류 ORA-01418 이 나면 무시)
DROP INDEX ux_wordbook_name;
DROP INDEX ux_inquiry_active;

ALTER TABLE member MODIFY (name VARCHAR2(50 CHAR));

ALTER TABLE word MODIFY (
  word       VARCHAR2(100 CHAR),
  meaning    VARCHAR2(500 CHAR),
  grammar    VARCHAR2(300 CHAR),
  example    VARCHAR2(1000 CHAR));

ALTER TABLE wordbook MODIFY (
  name           VARCHAR2(100 CHAR),
  description    VARCHAR2(500 CHAR),
  src_book_name  VARCHAR2(100 CHAR));

ALTER TABLE test MODIFY (book_name VARCHAR2(100 CHAR));

ALTER TABLE test_question MODIFY (
  question   VARCHAR2(500 CHAR),
  choice1    VARCHAR2(500 CHAR),
  choice2    VARCHAR2(500 CHAR),
  choice3    VARCHAR2(500 CHAR),
  choice4    VARCHAR2(500 CHAR));

ALTER TABLE inquiry MODIFY (
  word       VARCHAR2(100 CHAR),
  meaning    VARCHAR2(500 CHAR),
  reason     VARCHAR2(1000 CHAR),
  answer     VARCHAR2(1000 CHAR));

ALTER TABLE pwd_inquiry MODIFY (
  input_name VARCHAR2(50 CHAR),
  answer     VARCHAR2(1000 CHAR));

ALTER TABLE login_lock MODIFY (id_key VARCHAR2(30 CHAR));

ALTER TABLE audit_log MODIFY (
  target     VARCHAR2(300 CHAR),
  result     VARCHAR2(500 CHAR));

-- 인덱스 다시 만들기 (01_schema.sql 과 같은 정의)
CREATE UNIQUE INDEX ux_wordbook_name ON wordbook (member_no, LOWER(name));

CREATE UNIQUE INDEX ux_inquiry_active ON inquiry (
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN member_no END,
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN word END,
  CASE WHEN status IN ('RECEIVED','PROCESSING') THEN pos END);
