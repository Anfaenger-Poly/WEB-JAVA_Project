# 발표용 사실표

발표·ChatGPT 프롬프트·시연 대본의 수치는 이 표에서만 가져온다. (2026-12-06 확인)

## 프로젝트

| 항목 | 값 | 확인 방법 |
|---|---|---|
| 이름 | Wortschatz (독일어 단어장) | README |
| 한 줄 소개 | 독일어 단어를 찾아 나만의 단어집에 담고, 4지선다 시험과 오답 복습으로 외우는 웹 애플리케이션 | docs/README.md 첫 줄 |
| 주제 선정 계기 | 발표자가 독일에서 살며 학교를 다닌 경험 → 남들과 다른 주제 | 발표자 답변 |
| 기술 스택 | JDK 21 · Apache Tomcat 11 (Jakarta Servlet 6.0) · Oracle Database Free · JSP/JSTL 3.0 · JDBC(ojdbc11) · Eclipse | docs/README.md '개발 환경' |
| 프레임워크 | 사용하지 않음 (Spring 없이 Servlet·JSP·JDBC), 빌드 도구 없음 | docs/README.md |

## 분석·설계 산출물

| 항목 | 값 | 확인 방법 |
|---|---|---|
| 요구사항 명세 | v1 → v6 (6개 버전, 최종 `Wortschatz_SRS_FRS_v6_claude.xlsx`) | `ls docs \| grep SRS_FRS` |
| 요구사항 수 | 43개 = 기능 33 (USER 6 · WORD 2 · BOOK 8 · TEST 5 · INQ 3 · ADMIN 9) + 비기능 10 (DATA 7 · SYS 3) | SRS v6 '요구사항 목록' 시트 ID 집계 |
| 유스케이스 | 33개 (UC-01 ~ UC-33) | UseCase_v6.xlsx ID 집계 |
| 액터 | 비회원 · 회원 · 관리자 (3) | UseCase_v6.drawio umlActor |
| DB 테이블 | 12개 (MEMBER, WORD, WORDBOOK, WORDBOOK_WORD, TEST, TEST_QUESTION, WRONG_WORD, INQUIRY, PWD_INQUIRY, AUDIT_LOG, LOGIN_LOCK, SOURCE_LIMIT) | cws `user_tables` |
| 시퀀스 · 인덱스 | 8 · 18 | cws `user_sequences`, `user_indexes` |

## 구현 규모

| 항목 | 값 | 확인 방법 |
|---|---|---|
| Java 파일 | 112 | `find Wortschatz/src/main/java -name '*.java'` |
| 컨트롤러 | 50 (요청을 처리하는 클래스. controller 패키지 파일은 Controller 인터페이스·BaseController 포함 52) | controller 패키지에서 `implements Controller` 또는 `extends BaseController` 인 클래스 51 − BaseController 1 |
| JSP | 37 (+ 공통 조각 jspf 2) | `find Wortschatz/src/main/webapp -name '*.jsp'` |
| URI | 59개 (GET 31 · POST 28) | HandlerMapping.java `get(`/`post(` |
| URI 권한 | 비회원 8 · 회원 35 · 관리자 16 | HandlerMapping.java `Access.*` 집계 |
| 패키지 | framework 4 · controller 52 · member 7 · word 7 · wordbook 5 · test 11 · inquiry 5 · pwdinquiry 5 · common 4 · util 12 | 패키지별 find |

## 구조 (MVC)

- 모든 `*.do` 요청 → `EncodingFilter`(UTF-8) → `DispatcherServlet` → `HandlerMapping`(URI → Controller, GET/POST, 권한) → Controller → Service → DAO → Oracle, 결과 → JSP(`WEB-INF/jsp`)
- DispatcherServlet 이 한곳에서 로그인·권한 확인, 임시 비밀번호 사용자 제한, POST CSRF 토큰 검사를 한다
- Spring 없이 DispatcherServlet · HandlerMapping 으로 구현

## 보안

| 항목 | 내용 |
|---|---|
| 비밀번호 저장 | 비밀번호와 보안 질문 답을 PBKDF2 해시로 저장 |
| CSRF | 모든 POST 요청에서 CSRF 토큰 확인 |
| 로그인 잠금 | 5번 연속 실패 시 15분 제한, IP 별 시도 한도 |
| 임시 비밀번호 | 1일 유효, 한 번만 확인 가능, 이 비밀번호로 로그인하면 먼저 변경해야 함, 암호화(AES) 보관 |

## 기능 (사용자별)

| 구분 | 기능 |
|---|---|
| 비회원 | 로그인, 회원가입, 비밀번호 문의(임시 비밀번호 발급) |
| 회원 | 단어 목록·검색·상세, 단어집 만들기·수정·삭제·단어 담기·공개·복사, 4지선다 시험(독→한, 한→독)·채점·기록·오답 다시 풀기, 단어 추가 문의 |
| 관리자 | 회원 관리, 단어 등록·수정·삭제, CSV 일괄 등록, 단어 추가 문의 처리, 비밀번호 문의 처리 |

## 시험 규칙

- 기본 10문항, 직접 정할 수 있음. 오답 보기는 같은 품사 단어를 우선 사용
- 제한 시간 2시간, 모든 문항에 답해야 제출. 틀린 단어는 오답 목록에 쌓이고, 다시 맞히면 빠짐

## 데이터

| 항목 | 값 | 확인 방법 |
|---|---|---|
| 단어 CSV | A1 · A2 · B1 · B2 각 100개 (CEFR 등급) | `docs/wortschatz_*.csv` 행 수 |
| 등록 단어 | 401개 | cws `SELECT COUNT(*) FROM word` |

## 배운 점 (초안, 발표자 확인 필요)

- 프레임워크가 대신 해 주던 요청 처리를 직접 구현하며 MVC 동작 원리를 이해
- 요구사항 명세를 v1 → v6 로 고치며 구현 전 설계 다듬기의 중요성을 배움
- 한글이 바이트 단위 컬럼 길이를 넘던 문제(ORA-12899)를 글자(CHAR) 단위로 바꿔 해결
