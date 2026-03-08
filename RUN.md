# RUN

## 로컬 실행
- `cd frontend && npm run dev` (Vite: 0.0.0.0:5175)
- `cd backend && ./mvnw spring-boot:run` (8085)

## LLM 프록시 실호출 (Continue 데모)
로컬/개발 프로파일은 기본적으로 mock 스트리밍이 켜져 있으므로, 실호출을 하려면 아래 환경변수를 설정하세요.
```bash
export LLM_PROXY_MOCK_ENABLED=false
export LLM_PROXY_BASE_URL="https://api.groq.com/openai"
export LLM_PROXY_CHAT_PATH="/v1/chat/completions"
export LLM_PROXY_API_KEY="<YOUR_API_KEY>"
```
주의: API 키는 커밋/공유하지 말고 로컬 환경변수로만 관리하세요.
프론트는 dev 모드에서 `/api`와 `/v1`을 Vite proxy로 백엔드에 연결합니다.

## WSL2 + Tailscale에서 iPhone 접속
WSL2는 Windows와 네트워크가 분리되므로, iPhone에서 Tailscale IP로 접속하려면 portproxy가 필요합니다.
```bash
tools/setup-tailscale-portproxy.sh
```
출력된 명령을 Windows PowerShell(관리자)에서 실행하세요.

## 테스트
- `./scripts/verify.sh`
- `./scripts/verify.sh dashboard`
- `./scripts/verify.sh premium-calculator`
- `./scripts/verify.sh insta-lab`
- `node frontend/tests/orderCalculator.test.js`
- `cd backend && ./mvnw test`

## QA
- `scripts/verify.sh`는 타입체크, 빌드, 백엔드 테스트 뒤에 Playwright 기반 실제 브라우저 QA까지 수행합니다.
- 실제 브라우저 기동과 Playwright 시나리오 실행은 `scripts/e2e.sh`가 담당합니다.
- QA 서버는 기본 개발 서버와 충돌하지 않도록 별도 포트(`18085`, `15175`)와 별도 H2 파일(`backend/target/verify/qa-db`)을 사용합니다.
- 기본 시나리오는 `frontend/tests/qa` 아래에 있으며, 체크 포인트는 `QA_CHECKLIST.md`에 정리합니다.

## 변경 파일
- `AGENTS.md`
- `SPEC.md`
- `ASSUMPTIONS.md`
- `QUESTIONS.md`
- `PLAN.md`
- `RUN.md`
- `backend/src/test/java/com/bomin/todo/manualorder/ManualOrderServiceTest.java`
- `backend/src/main/java/com/bomin/todo/manualorder/BasePriceType.java`
- `backend/src/main/java/com/bomin/todo/manualorder/ManualOrderCalculation.java`
- `backend/src/main/java/com/bomin/todo/manualorder/ManualOrderCalculator.java`
- `backend/src/main/java/com/bomin/todo/manualorder/ManualOrderContext.java`
- `backend/src/main/java/com/bomin/todo/manualorder/ManualOrderOrderFactory.java`
- `backend/src/main/java/com/bomin/todo/manualorder/ManualOrderService.java`
- `backend/src/main/java/com/bomin/todo/manualorder/ManualOrderValidator.java`
- `backend/src/main/java/com/bomin/todo/manualorder/OrderType.java`
- `backend/src/main/java/com/bomin/todo/manualorder/RoundingRule.java`
- `backend/src/main/java/com/bomin/todo/manualorder/SellQtyMode.java`
- `backend/src/main/java/com/bomin/todo/manualorder/Validity.java`
- `backend/src/main/java/com/bomin/todo/manualorder/dto/ManualOrderItem.java`
- `backend/src/main/java/com/bomin/todo/manualorder/dto/ManualOrderRequest.java`
- `backend/src/main/java/com/bomin/todo/manualorder/dto/ManualOrderResponse.java`
- `backend/src/main/java/com/bomin/todo/manualorder/dto/ManualOrderSummary.java`
- `backend/src/main/java/com/bomin/todo/manualorder/dto/ValidationIssue.java`
- `frontend/src/stores/manualOrder.ts`
- `frontend/src/components/ManualOrderForm.vue`
- `frontend/src/components/ManualOrderSummary.vue`
- `frontend/src/components/ManualOrderList.vue`
- `frontend/src/App.vue`
- `frontend/src/orderCalculator.d.ts`
- `frontend/src/vite-env.d.ts`

## 롤백/주의사항
- 롤백은 `git revert <commit>`으로 각 단계 커밋을 되돌린다.
- 외부 시세 조회 없이 수동 입력만 전제한다.
