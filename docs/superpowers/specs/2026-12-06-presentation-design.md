# Wortschatz 프로젝트 발표 자료 설계

작성 : 2026-12-06

## 목적

강의 프로젝트 발표(강사·수강생 평가, 5분)용 자료를 만든다.
같은 내용으로 **ChatGPT 가 최선으로 만든 PPT** 와 **Claude 가 최선으로 만든 PPT** 를 각각 준비해, 사용자가 비교해 고른다.

## 정해진 것 (사용자 답변)

| 항목 | 내용 |
|---|---|
| 청중 | 강사와 수강생, 평가하는 자리 |
| 평가 기준 | 받은 것 없음 |
| 시간 | 5분, 현장 시연 없음 |
| 주제 선정 계기 | 독일에서 살며 학교를 다닌 경험 → 남들과 다른 주제 |
| 시연 | 발표에는 캡처 또는 짧은 GIF. 시연 영상은 교수님께 따로 보냄 (길이·내용 지침 없음) |
| 템플릿 | 없음, Claude 가 정함 |
| 원칙 | Claude 는 Claude 의 최선, GPT 는 GPT 의 최선. 서로 맞추지 않는다 |
| 필수 그림 | DB 구조(ERD), MVC 구조, 유스케이스, 클래스 다이어그램 |
| 클래스 다이어그램 범위 | A안 : 시험 기능 하나를 위에서 아래까지 (15개 안팎) |

## Claude 가 정한 것 (사용자가 고칠 수 있음)

- **구성** : 강의 산출물 순서(분석 → 설계 → 구현). 9장, 장당 30초 남짓
  1 표지 · 2 주제 선정 · 3 유스케이스(요구사항 포함) · 4 DB 구조(ERD) · 5 MVC 구조 · 6 클래스 다이어그램 · 7 보안·구현 포인트 · 8 실행 화면 + 시험 GIF · 9 배운 점·마무리
  그림 장은 전체를 설명하지 않고 강조할 한두 곳에 표시를 한다.
- **그림 준비**
  - 유스케이스 : 루트의 `Wortschatz_UseCase_v6.drawio` 첫 페이지 (docs 의 같은 이름 파일과 글자·위치 동일, 두 번째 페이지는 복사본) → draw.io 데스크톱 CLI 로 PNG
  - ERD : `docs/Wortschatz_ERD.drawio` → PNG (현재 cws 스키마 12개 테이블과 맞는지 확인)
  - MVC 구조 : 새로 그림. 요청 → EncodingFilter → DispatcherServlet(로그인·권한·CSRF 검사) → HandlerMapping → Controller → Service → DAO → Oracle, 결과 → JSP
  - 클래스 다이어그램 : 새로 그림. DispatcherServlet, HandlerMapping → Controller 인터페이스, BaseController → 시험 컨트롤러 → TestService/TestServiceImpl, QuestionGenerator → TestDAO/TestDAOImpl, WrongWordDAO → TestVO, QuestionVO, WrongWordVO. 실제 소스의 메서드·관계를 읽고 그린다
  - 새로 그린 두 그림은 `.drawio` 원본도 함께 남긴다 (나중에 고칠 수 있게)
- **강조점**
  - Spring 없이 DispatcherServlet·HandlerMapping 으로 요청 처리 흐름 구현 (누가 어떻게 짰는지에 대한 표현은 넣지 않음)
  - 보안 설계 : PBKDF2 해시, CSRF 토큰, 로그인 잠금, 임시 비밀번호 암호화
  - 요구사항 명세 v1 → v6 반복 개선
- **배운 점 초안** : MVC 동작 원리 이해 / 구현 전 설계 다듬기의 중요성 / 한글 컬럼 길이 문제(ORA-12899)를 CHAR 단위로 해결
- **디자인 (Claude PPT)** : 흰 배경, 진한 회색 글자, 강조색은 독일 국기에서 딴 진한 빨강 하나, 맑은 고딕
- **실행 화면** : 캡처 위주, 시험(문항 선택 → 제출 → 채점) 흐름만 5~8초 GIF. 앱을 직접 띄워 Claude 가 캡처·GIF 제작
- **교수님용 영상** : 2~3분, 일반 사용자 흐름 + 관리자 기능. 장면별로 나눠 녹화하고 Clipchamp 로 잇는다. 장면별 대본을 Claude 가 작성

## 방법 (Approaches)

| 방법 | 내용 | 결정 |
|---|---|---|
| A. python-pptx 로 직접 생성 | 깔끔하고 통제 쉬움, 장식 적음 | 처음 추천했으나, 비교 편의는 기준이 아니라는 사용자 지적으로 제외 |
| B. ppt-master (디자인 중심 제작 도구) | 편집 가능한 .pptx, 시각적 완성도 높음 | **채택** - Claude 의 최선 |
| C. HTML 슬라이드 | 웹 형식 | 제외 - 발표장에서 PowerPoint 로 띄워야 함 |

ChatGPT 프롬프트는 디자인·구성 방식을 지시하지 않는다. 프로젝트 사실, 청중, 제약, 강조점만 주고 나머지는 GPT 가 정하게 한다. ChatGPT 는 레포를 볼 수 없으므로 필요한 사실(수치 포함)은 모두 프롬프트에 넣고, 캡처 자리는 비워 두게 한다.
그림 네 장(PNG)은 프롬프트와 함께 ChatGPT 에 첨부하도록 안내한다 (GPT 가 다시 그리지 않고 그대로 쓰게).

## 결과물

1. `docs/발표/ChatGPT_프롬프트.md` - 붙여 넣을 프롬프트
2. `docs/발표/Wortschatz_발표_Claude.pptx` - 발표 노트 포함
3. `docs/발표/images/` - 다이어그램 4장(PNG), 실행 화면 캡처, 시험 GIF
   새로 그린 MVC·클래스 다이어그램 원본 `.drawio` 는 `docs/` 에
4. `docs/발표/시연영상_대본.md` - 교수님용 영상 장면별 대본

## 제외 (Non-goals)

- 발표 중 라이브 시연
- 시연 영상 녹화·편집 자체 (사용자가 함)
- 앱 코드 수정

## 주의

- 캡처에는 실습용 데이터만 보이게 한다. 비밀번호 입력란은 비운 상태로 찍는다.
- 발표 수치(파일 수, 단어 수 등)는 만들 때 레포와 DB 에서 다시 확인한다.
