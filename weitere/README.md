# Wortschatz (독일어 단어장)

독일어 단어를 찾아 나만의 단어집에 담고, 4지선다 시험과 오답 복습으로 외우는 웹 애플리케이션입니다.
프레임워크 없이 Servlet · JSP · JDBC 로 만든 MVC 구조입니다.

## 주요 기능

| 구분 | 기능 |
|---|---|
| 회원 | 가입, 로그인·로그아웃, 정보 수정, 탈퇴, 비밀번호 문의(임시 비밀번호 발급) |
| 단어 | 단어 목록·검색, 상세 보기 (품사, 뜻, 문법 정보, 예문) |
| 단어집 | 만들기·수정·삭제, 단어 담기·빼기, 공개 설정, 다른 회원의 공개 단어집 복사 |
| 시험 | 4지선다(독→한, 한→독), 답 임시 저장, 채점, 시험 기록, 오답 다시 풀기 |
| 단어 추가 문의 | 없는 단어 신청, 처리 상태 확인, 접수 취소 |
| 관리자 | 회원 관리, 단어 등록·수정·삭제, CSV 일괄 등록, 문의 처리 |

비로그인 상태에서는 로그인, 회원가입, 비밀번호 문의만 이용할 수 있습니다.

## 개발 환경

| 항목 | 내용 |
|---|---|
| Java | JDK 21 |
| WAS | Apache Tomcat 11.0 (Jakarta Servlet 6.0) |
| DB | Oracle Database Free (PDB `FREEPDB1`, 계정 `cws`) |
| 라이브러리 | ojdbc11, JSTL 3.0 (`WEB-INF/lib` 에 포함, [라이선스](#포함한-라이브러리의-라이선스)) |
| IDE | Eclipse (Dynamic Web Project, 인코딩 UTF-8) |

Maven·Gradle 같은 빌드 도구는 쓰지 않습니다.

## 실행 방법

처음 설치한다면 단계별 안내와 오류 해결법을 담은 [실행 가이드](실행가이드.md)를 보세요.

### 1. 데이터베이스 준비

접속 정보는 [ConnectionFactory.java](../Wortschatz/src/main/java/kr/ac/kopo/util/ConnectionFactory.java) 에 있으며 `FREEPDB1` 의 `cws` 계정을 기준으로 합니다. 계정 만드는 방법은 [실행 가이드](실행가이드.md) 1-2 에 있습니다.
환경이 다르면 이 파일의 URL·계정을 바꿉니다.

아래 순서대로 실행합니다.

1. [01_schema.sql](../Wortschatz/sql/01_schema.sql) : 테이블, 시퀀스, 인덱스 생성
2. [02_seed.sql](../Wortschatz/sql/02_seed.sql) : 샘플 단어 20개와 관리자 계정 생성

> **주의** : `01_schema.sql` 은 같은 이름의 테이블(`MEMBER`, `WORD`, `TEST` 등 12개)과 시퀀스를 **먼저 삭제**합니다.
> 다시 실행하면 저장된 데이터가 모두 사라집니다.

관리자 계정의 아이디와 초기 비밀번호는 `02_seed.sql` 의 주석에 있습니다.
실습용 값이므로 서버에 배포할 때는 로그인한 뒤 바로 바꾸세요.

### 2. Eclipse 에서 열기

1. Eclipse 에 Tomcat 11 런타임을 `Apache Tomcat v11.0` 이름으로 등록합니다.
2. `File > Import > General > Existing Projects into Workspace` 에서 `Wortschatz` 폴더를 선택합니다.
3. 프로젝트를 `Run As > Run on Server` 로 실행합니다.
4. 브라우저에서 `http://localhost:8080/Wortschatz/` 로 접속합니다. (Tomcat 기본 포트 기준)

### 3. 암호화 키 설정 (선택)

비밀번호 문의에서 발급한 임시 비밀번호는 환경 변수 `WORTSCHATZ_KEY` (Base64 로 인코딩한 32바이트)로 암호화해 보관합니다.
변수가 없으면 서버를 시작할 때마다 임시 키를 만들기 때문에, **재시작 전에 발급한 임시 비밀번호는 화면에서 볼 수 없게 됩니다.**

키는 PowerShell 에서 다음과 같이 만들 수 있습니다.

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

만든 값은 Eclipse 의 Tomcat 실행 설정(`Open launch configuration > Environment`)에 등록합니다. 키는 저장소에 올리지 마세요.

## 단어 일괄 등록 (CSV)

관리자로 로그인한 뒤 `CSV 일괄 등록` 메뉴에서 올립니다.

```csv
단어,품사,뜻,문법 정보,예문
Tisch,명사,"탁자, 책상","der, -e",Das Buch liegt auf dem Tisch.
```

- UTF-8 (BOM 허용), 최대 5MB, 헤더를 제외하고 5,000행까지
- 품사 : `명사`, `동사`, `형용사`, `부사`, `기타`, `미지정`
- 쉼표가 들어 있는 값은 큰따옴표로 감쌉니다.
- 형식이 잘못된 행과 이미 등록된 단어(단어+품사)는 건너뛰고 나머지를 저장합니다.

예제 파일

| 파일 | 단어 수 |
|---|---|
| [sample_words.csv](../Wortschatz/sql/sample_words.csv) | 소량의 시험용 샘플 |
| [wortschatz_A1.csv](wortschatz_A1.csv) | 100 |
| [wortschatz_A2.csv](wortschatz_A2.csv) | 100 |
| [wortschatz_B1.csv](wortschatz_B1.csv) | 100 |
| [wortschatz_B2.csv](wortschatz_B2.csv) | 100 |

## 동작 규칙

**시험**
- 문항 수는 기본 10개이며 직접 정할 수 있습니다. 출제 가능한 수가 더 적으면 확인 후 시작합니다.
- 오답 보기는 같은 품사의 단어를 우선 사용합니다.
- 제한 시간은 2시간이고, 모든 문항에 답해야 제출할 수 있습니다.
- 한 단어집에서 새 시험을 시작하면 진행 중이던 시험은 종료됩니다.
- 틀린 단어는 오답 목록에 쌓이고, 다시 맞히면 빠집니다.

**계정 보호**
- 로그인에 5번 연속 실패하면 15분 동안 제한됩니다. IP 별 시도 한도도 있습니다.
- 비밀번호와 보안 질문의 답은 PBKDF2 해시로 저장합니다.
- 모든 POST 요청은 CSRF 토큰을 확인합니다.
- 임시 비밀번호는 1일 동안 유효하고 한 번만 확인할 수 있으며, 이 비밀번호로 로그인하면 먼저 변경해야 합니다.
- 세션 쿠키의 `Secure` 속성은 로컬 실습용으로 꺼져 있습니다. HTTPS 서버에 배포할 때는
  [AppContextListener.java](../Wortschatz/src/main/java/kr/ac/kopo/framework/AppContextListener.java) 에서 켭니다.

## 구조

모든 `*.do` 요청은 `DispatcherServlet` 이 받아 다음 순서로 처리합니다.

```
요청 → DispatcherServlet → HandlerMapping → Controller → Service → DAO → Oracle
                                                ↓
                                              JSP (WEB-INF/jsp)
```

```
WEB-JAVA-Wortschatz
├─ Wortschatz                     Eclipse 프로젝트
│  ├─ sql                         스키마·초기 데이터
│  ├─ src/main/java/kr/ac/kopo
│  │  ├─ framework                DispatcherServlet, HandlerMapping, 필터·리스너
│  │  ├─ controller               요청 처리 (기능별 하위 패키지)
│  │  ├─ member · word · wordbook · test · inquiry · pwdinquiry
│  │  │                           도메인별 vo / dao / service
│  │  ├─ common                   감사 기록·잠금 카운터 DAO
│  │  └─ util                     DB 연결, 트랜잭션, 암호화, CSV 파서 등
│  ├─ src/main/webapp             JSP, CSS, 설정, 라이브러리
│  └─ 프로젝트URI정보.txt          URI · Controller · 권한 목록
└─ weitere                        설계 문서와 부가 자료
```

## 관련 문서

- [URI 정보](../Wortschatz/프로젝트URI정보.txt)
- [ERD](Wortschatz_ERD.drawio) ([Mermaid 원본](Wortschatz_ERD.mmd.txt))
- [유스케이스 다이어그램](Wortschatz_UseCase_v6.drawio) · [유스케이스 명세](Wortschatz_UseCase_v6.xlsx)
- [요구사항 명세 (SRS/FRS)](Wortschatz_SRS_FRS_v6_claude.xlsx)

## 포함한 라이브러리의 라이선스

`Wortschatz/src/main/webapp/WEB-INF/lib` 의 JAR 는 이 프로젝트가 만든 것이 아니며, 각 배포처의 라이선스를 따릅니다.
세 파일 모두 받은 그대로이며 수정하지 않았습니다.

| 파일 | 버전 · 출처 | 라이선스 |
|---|---|---|
| `ojdbc11.jar` | 23.26.1.0.0 · Oracle Database Free 26ai 설치 폴더의 `jdbc\lib` | Oracle Free Use Terms and Conditions ([사본](licenses/Oracle_Free_Use_Terms.txt)) |
| `jakarta.servlet.jsp.jstl-3.0.1.jar` | Eclipse Foundation (Jakarta Standard Tag Library 구현) | Eclipse Public License 2.0 (JAR 안 `META-INF/LICENSE.md`, `NOTICE.md`) |
| `jakarta.servlet.jsp.jstl-api-3.0.2.jar` | Eclipse Foundation (Jakarta Standard Tag Library API) | Eclipse Public License 2.0 (JAR 안 `META-INF/LICENSE.md`, `NOTICE.md`) |

Oracle JDBC 드라이버는 약관에 따라 수정하지 않은 상태로 재배포할 수 있으며, 재배포할 때는 약관 사본을 함께 포함해야 합니다.
새 버전이 필요하면 [Oracle JDBC 다운로드 페이지](https://www.oracle.com/database/technologies/appdev/jdbc-downloads.html)에서 받습니다.
