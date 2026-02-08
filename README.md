# bomin-todo

해외 3배 레버리지 ETF(TQQQ/SOXL 등) 손매매 “무한매수” 보조 화면을 제공하는 프로젝트입니다.
사용자가 영웅문S(키움) 앱에서 입력해야 하는 주문 값을 헷갈리지 않도록, 입력값을 기반으로
`평단이하 매수`, `기준가+가산율 매수(체결 유도용)`, `평단 기반 익절 매도` 주문을 한눈에 보여줍니다.

## 핵심 기능
- 초2 아동용 “숙제별 제한시간 수학 문제 풀기” 게임형 모바일 웹앱
- 아이디/비밀번호 로그인(미가입 시 자동 가입)
- 수동 입력 기반 주문 계산(외부 시세 조회 없음)
- 주문 3종 목록과 가격/수량/유형/유효기간 표시
- 입력 검증 및 경고 메시지 제공
- 프론트 Pinia store 중심 단방향 데이터 흐름
- 백엔드 계산/검증/주문 생성 책임 분리 + In/Out DTO Builder 패턴
- 날짜별 투두 CRUD 및 우선순위 관리
- 드래그/정렬 순서 저장(백엔드 정렬 API)

## 아키텍처 개요
- Frontend: Vue 3 + Vite + Pinia
- Backend: Spring Boot + MyBatis + H2
- 데이터 흐름(현재 화면 기준):
  1) 사용자 입력 → Pinia store
  2) 계산 로직(`frontend/src/orderCalculator.js`) 실행
  3) 결과 요약/주문 리스트 렌더링

## 백엔드 구성
- 수동 주문 계산 도메인 패키지: `backend/src/main/java/com/bomin/todo/manualorder`
  - `ManualOrderValidator`: 필수 입력 및 비율 검증
  - `ManualOrderCalculator`: 금액/가격/수량 계산
  - `ManualOrderOrderFactory`: 주문/요약/경고 생성
  - `ManualOrderService`: 검증 → 계산 → 결과 조립
- DTO (Builder 패턴)
  - In: `ManualOrderRequest`
  - Out: `ManualOrderResponse`, `ManualOrderSummary`, `ManualOrderItem`, `ValidationIssue`

## 투두 기능
- API
  - `GET /api/todos?date=YYYY-MM-DD`
  - `POST /api/todos`
  - `PUT /api/todos/{id}`
  - `PUT /api/todos/order`
  - `DELETE /api/todos/{id}`
- Frontend store: `frontend/src/stores/todos.ts`
- Backend 서비스/컨트롤러: `backend/src/main/java/com/bomin/todo/service/TodoService.java`, `backend/src/main/java/com/bomin/todo/controller/TodoController.java`

## 프론트 구성
- Pinia store: `frontend/src/stores/manualOrder.ts`, `frontend/src/stores/quest.ts`, `frontend/src/stores/auth.ts`
- 화면 구성
  - 보민 숙제 퀘스트: `frontend/src/pages/LoginPage.vue`, `frontend/src/pages/DashboardPage.vue`, `frontend/src/pages/TimerPage.vue`, `frontend/src/pages/SuccessPage.vue`
  - 관리자 회원 관리: `frontend/src/pages/AdminUsersPage.vue` (`/admin/users`)

## 관리자
- `/admin/users`는 admin/admin으로 로그인한 세션만 접근 가능
  - 입력 폼: `frontend/src/components/ManualOrderForm.vue`
  - 요약: `frontend/src/components/ManualOrderSummary.vue`
  - 주문 리스트: `frontend/src/components/ManualOrderList.vue`
  - 컨테이너: `frontend/src/App.vue`

## 검증/계산 규칙 요약
- 필수값: 종목, 평단, 기준가, 비율 A/B, 가산율, 익절률, 라운딩 규칙
- 예산: 총투입금 또는 (1회차 매수금 × 분할횟수)
- 비율 합계는 1.0(허용 오차 0.001)
- 라운딩: 기본 정수 내림, 옵션으로 소수점 허용
- 경고: 수량 0, 금액 부족 등

## 테스트
- Frontend: `node frontend/tests/orderCalculator.test.js`
- Frontend(Quest): `cd frontend && yarn test:quest`
- Backend: `cd backend && ./mvnw test`

## 로컬 실행
- Frontend: `cd frontend && yarn && yarn dev`
- Backend: `cd backend && ./mvnw spring-boot:run`

## 빌드/프리뷰
- `cd frontend && yarn build`
- `cd frontend && yarn preview`

## 오프라인 환경
- 외부 CDN/외부 폰트/외부 이미지 링크 없이 동작하도록 구성합니다.

## 포트
- Frontend: `http://localhost:5175` (Vite 기본)
- Backend: `http://localhost:8085` (Spring Boot 기본)

## 리포 구조
- `frontend/`: Vue 앱, Pinia store, 수동 주문 화면
- `backend/`: Spring Boot API, 수동 주문 도메인 로직
- `docs/`: 참고 문서

## 비고
- 기능 추가/대규모 UI 변경 없이 최소 변경 리팩토링을 목표로 합니다.
