# RUN

## 로컬 실행
- `cd frontend && npm run dev`
- `cd backend && ./mvnw spring-boot:run`

## 테스트
- `node frontend/tests/orderCalculator.test.js`
- `cd backend && ./mvnw test`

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
