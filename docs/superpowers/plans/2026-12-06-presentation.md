# Wortschatz 발표 자료 제작 계획

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 5분 평가 발표용 자료(다이어그램 4장, 실행 화면 캡처·시험 GIF, ChatGPT 프롬프트, Claude PPTX, 교수님용 시연 영상 대본)를 만든다.

**Architecture:** 다이어그램은 draw.io 원본(.drawio)을 두고 draw.io 데스크톱 CLI 로 PNG 를 뽑는다. 실행 화면은 앱을 별도 CATALINA_BASE Tomcat 으로 띄우고, Edge headless 를 Node 내장 WebSocket 으로 CDP 제어해 캡처하며, GIF 는 Pillow 로 합친다. PPTX 는 ppt-master 스킬로 만들고 PowerPoint COM 으로 PNG 렌더해 검수한다.

**Tech Stack:** draw.io Desktop (`C:\Program Files\draw.io\draw.io.exe`), Tomcat 11.0.25, JDK 21, Oracle FREEPDB1/cws, Edge (`C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe`), Node 24 (내장 WebSocket), Python 3.14 + Pillow 12.3 + python-pptx 1.0.2, PowerPoint(Office16), ppt-master 스킬.

**Spec:** `docs/superpowers/specs/2026-12-06-presentation-design.md`

## Global Constraints

- 결과물 위치 : `docs/발표/` (프롬프트·대본·PPTX), `docs/발표/images/` (PNG·GIF), 새 다이어그램 원본 `.drawio` 는 `docs/`
- 도구 스크립트(캡처·GIF·렌더)는 레포에 넣지 않고 세션 스크래치 폴더에 둔다
- 발표 : 9장 — 1 표지 · 2 주제 선정 · 3 유스케이스(요구사항 포함) · 4 DB 구조(ERD) · 5 MVC 구조 · 6 클래스 다이어그램 · 7 보안·구현 포인트 · 8 실행 화면 + 시험 GIF · 9 배운 점·마무리
- 발표 시간 5분, 발표 노트 전체 1,500자 이하 (한국어 낭독 약 300자/분)
- Claude PPT 디자인 : 흰 배경, 진한 회색 글자, 강조색 진한 빨강 하나, 글꼴 맑은 고딕
- MVC 문구는 "Spring 없이 DispatcherServlet·HandlerMapping 으로 구현". 누가 짰는지 표현은 넣지 않는다
- ChatGPT 프롬프트는 디자인·레이아웃을 지시하지 않는다 (사실·청중·제약·강조점만)
- 앱 코드는 수정하지 않는다. 시연·캡처용 데이터는 전용 데모 계정으로 만든다 (기존 admin·회원 데이터의 시험 기록·오답 목록을 바꾸지 않기 위해)
- 공개 레포라 커밋은 로컬까지만. push 는 사용자 확인 후

## Review Focus

1. 다른 PC 에서 PPTX 를 열 때 한글 글꼴이 바뀌거나 깨짐 → 모든 텍스트 런이 맑은 고딕인지 Task 6 에서 검사
2. 다이어그램 글자가 슬라이드 크기에서 너무 작음 → PNG 를 1600px 폭으로 뽑고, 슬라이드 렌더에서 가장 작은 글자를 눈으로 확인 (Task 1~3, 6)
3. 캡처에 실제 개인정보(이메일·실명)가 보임 → 데모 계정만 쓰고, 회원 관리 화면은 캡처하지 않음. 캡처 후 이미지 목록을 눈으로 검사 (Task 4)
4. GIF 가 PowerPoint 에서 안 움직이거나 너무 큼 → 프레임 수 > 1, 반복 재생(loop=0), 3MB 이하 확인 (Task 4)
5. 발표·프롬프트의 수치가 실제와 다름 → Task 0 의 사실표 한 곳에서만 수치를 가져온다

---

### Task 0: 사실표 만들기

**Files:**
- Create: `docs/발표/facts.md` — 발표·프롬프트·대본이 공통으로 쓰는 수치와 사실

**Interfaces:**
- Produces: `docs/발표/facts.md` 의 표 (항목 | 값 | 확인 방법). 이후 모든 Task 는 수치를 이 파일에서만 가져온다

- [ ] **Step 1: 수치 수집**
  Java 파일 수, 컨트롤러 수, JSP 수(`Wortschatz/src` 기준 find), 테이블 12·시퀀스 8·인덱스 18(cws 조회), 단어 수(cws `word`), CSV 등급별 단어 수, 요구사항 명세 버전(v1~v6 파일), 유스케이스 수(UseCase_v6.xlsx 행 수), 보안 기능 목록(README '계정 보호' 절), 기술 스택(README '개발 환경').
- [ ] **Step 2: 검증** — 표의 각 값 옆에 확인 명령을 적고 다시 실행해 같은 값이 나오는지 확인

### Task 1: 기존 다이어그램 PNG (유스케이스, ERD)

**Files:**
- Create: `docs/발표/images/usecase.png`, `docs/발표/images/erd.png`

**Interfaces:**
- Produces: 위 PNG 2장 (폭 1600px 이상)

- [ ] **Step 1: ERD 가 현재 스키마와 맞는지 확인** — `docs/Wortschatz_ERD.drawio` 의 테이블 이름 12개가 cws `user_tables` 12개와 같은지 비교. 다르면 멈추고 사용자에게 보고 (ERD 수정은 범위 밖)
- [ ] **Step 2: 내보내기** — `draw.io.exe -x -f png -p 0 --width 1600 -o <out> <in>` (유스케이스는 루트 `Wortschatz_UseCase_v6.drawio` 의 첫 페이지 `-p 0`)
- [ ] **Step 3: 검증** — 두 파일이 존재하고 폭 ≥ 1600px (Pillow 로 크기 출력), Read 로 열어 내용이 잘리지 않았는지 확인

### Task 2: MVC 구조 다이어그램

**Files:**
- Create: `docs/Wortschatz_MVC.drawio`, `docs/발표/images/mvc.png`

**Interfaces:**
- Consumes: `framework/DispatcherServlet.java`, `framework/HandlerMapping.java`, `framework/EncodingFilter.java` 의 실제 처리 순서

- [ ] **Step 1: 소스 읽기** — DispatcherServlet.service() 의 검사 순서(로그인, 권한, 임시 비밀번호 제한, CSRF)와 forward/redirect 처리를 확인
- [ ] **Step 2: 그리기** — 왼쪽→오른쪽 흐름: 브라우저 → EncodingFilter → DispatcherServlet(검사 항목을 소제목으로) → HandlerMapping(URI→Controller 표) → Controller → Service → DAO → Oracle(cws), Controller 결과 → JSP → 브라우저. Model/View/Controller 영역을 색 띠로 묶는다. 강조색 진한 빨강은 DispatcherServlet 한 곳만
- [ ] **Step 3: 내보내기·검증** — Task 1 과 같은 명령으로 PNG, Read 로 열어 화살표 방향과 글자 확인

### Task 3: 클래스 다이어그램 (시험 기능)

**Files:**
- Create: `docs/Wortschatz_ClassDiagram_Test.drawio`, `docs/발표/images/class_test.png`

**Interfaces:**
- Consumes: `framework/`, `controller/Controller.java`, `controller/BaseController.java`, 시험 관련 컨트롤러, `test/service/*`, `test/dao/*`, `test/vo/*` 소스

- [ ] **Step 1: 대상 확정** — `HandlerMapping` 에서 `/test/` URI 에 매핑된 컨트롤러를 찾아 목록화. 전체 15개 안팎이 되도록 컨트롤러는 시작·제출·결과 3개 이내로 고른다
- [ ] **Step 2: 그리기** — UML 표기: 인터페이스 «interface», 구현(점선+빈 삼각형), 상속(실선+빈 삼각형), 의존(점선 화살표). 클래스마다 핵심 public 메서드 2~4개만 (실제 시그니처 그대로). 필드는 VO 에만 주요 3~5개
- [ ] **Step 3: 내보내기·검증** — PNG 출력, 다이어그램의 클래스·메서드 이름을 소스에서 grep 해 모두 존재하는지 확인 (없는 이름 0개)

### Task 4: 실행 화면 캡처와 시험 GIF

**Files:**
- Create: `docs/발표/images/screen_*.png` (3~4장), `docs/발표/images/test_flow.gif`
- 스크래치: Tomcat base, `capture.mjs`(Edge CDP), `make_gif.py`

**Interfaces:**
- Produces: `screen_login.png`, `screen_wordlist.png`, `screen_wordbook.png`, `screen_result.png`, `test_flow.gif`

- [ ] **Step 1: 앱 띄우기** — 메모리 `app-verify-without-eclipse` 절차(javac → 별도 CATALINA_BASE → `catalina.bat run`), 8080 응답 302 확인
- [ ] **Step 2: 데모 데이터** — 앱 회원가입으로 데모 계정(`demo01`, 이름 `데모`, 이메일 `demo@wortschatz.local`) 생성, 단어집 `A1 기초` 에 A1 단어 10개 담기. 비밀번호는 스크래치에만 기록
- [ ] **Step 3: 캡처 스크립트** — Edge `--headless=new --remote-debugging-port=9222 --window-size=1280,800`, Node 내장 WebSocket 으로 `Page.navigate` / `Runtime.evaluate`(입력·클릭) / `Page.captureScreenshot`. 비밀번호 입력란은 비운 상태의 로그인 화면을 찍는다
- [ ] **Step 4: GIF** — 시험 시작(5문항) → 보기 선택 2~3번 → 제출 → 결과 화면을 프레임 6~10장으로 캡처, Pillow `save(..., save_all=True, duration=[...], loop=0)`, 결과 화면 프레임은 2초 유지
- [ ] **Step 5: 검증** — 각 PNG 를 Read 로 열어 개인정보 없음 확인, GIF 프레임 수 > 1·loop=0·크기 ≤ 3MB 출력
- [ ] **Step 6: 정리** — Tomcat 중지, 8080 비었는지 확인. 데모 계정은 남겨 두고(영상 녹화에 재사용) 보고에 적는다

### Task 5: ChatGPT 프롬프트

**Files:**
- Create: `docs/발표/ChatGPT_프롬프트.md`

**Interfaces:**
- Consumes: `docs/발표/facts.md`, Task 1~4 의 이미지 파일 이름

- [ ] **Step 1: 작성** — 구성: (1) 역할과 목표(5분 평가 발표 PPT, 너의 최선) (2) 청중·상황 (3) 발표자 배경(독일 거주·학교 경험) (4) 프로젝트 사실(facts.md 그대로) (5) 필수 내용 9장 흐름과 강조점 (6) 첨부 이미지 목록과 각각 어느 장에 쓰는지, 다시 그리지 말 것 (7) 산출물 요구: 편집 가능한 .pptx, 장마다 발표 노트, 노트 합계 1,500자 이하 (8) 지어내지 말 것(수치·기능은 주어진 것만). 디자인·색·레이아웃 지시는 넣지 않는다
- [ ] **Step 2: 검증** — 프롬프트의 수치를 facts.md 와 대조(불일치 0), 디자인 지시 단어(색 이름, 글꼴, 레이아웃) grep 결과 0

### Task 6: Claude PPTX

**Files:**
- Create: `docs/발표/Wortschatz_발표_Claude.pptx`

**Interfaces:**
- Consumes: facts.md, images/*, 스펙의 9장 구성·디자인·배운 점 초안

- [ ] **Step 1: ppt-master 실행** — 스킬의 Mandatory Load Order 를 따르고 Generate PPTX Default 경로로 만든다. 입력: 9장 구성, 장별 핵심 문장, 이미지, 디자인 제약(흰 배경·진한 빨강·맑은 고딕), 장마다 발표 노트
- [ ] **Step 2: 렌더 검수** — PowerPoint COM 으로 슬라이드를 PNG 로 내보내 Read 로 9장 모두 확인 (글자 넘침, 그림 잘림, 강조 표시 위치)
- [ ] **Step 3: 형식 검사** — python-pptx 로 슬라이드 수 = 9, 모든 텍스트 런 글꼴(지정된 경우) = 맑은 고딕, 노트 합계 ≤ 1,500자, 그림 슬라이드에 이미지 존재 출력

### Task 7: 교수님용 시연 영상 대본

**Files:**
- Create: `docs/발표/시연영상_대본.md`

- [ ] **Step 1: 작성** — 2~3분, 장면 6~8개. 장면마다: 길이(초), 시작 화면, 클릭·입력 순서, 말하거나 자막으로 넣을 한 줄. 일반 흐름(로그인→검색→단어집→시험→오답) + 관리자(단어 등록 또는 CSV 일괄 등록, 문의 처리). 녹화 준비(브라우저 125%, 데모 계정, 알림 끄기)와 Clipchamp 로 잇는 방법 포함
- [ ] **Step 2: 검증** — 대본의 URL·메뉴 이름이 실제 JSP/링크 텍스트와 같은지 grep 대조, 장면 길이 합 120~180초

### Task 8: 마무리

- [ ] **Step 1:** 결과물 목록과 위치를 사용자에게 보고, 스펙·계획·결과물을 로컬 커밋 (push 는 사용자 확인 후)
