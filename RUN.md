# RUN

## 로컬 실행
- `cd frontend && npm run dev`

## 테스트
- `node frontend/tests/orderCalculator.test.js`

## 변경 파일
- `AGENTS.md`
- `SPEC.md`
- `ASSUMPTIONS.md`
- `QUESTIONS.md`
- `PLAN.md`
- `frontend/tests/orderCalculator.test.js`
- `frontend/src/orderCalculator.js`
- `frontend/src/App.vue`

## 롤백/주의사항
- 롤백은 `git revert <commit>`으로 각 단계 커밋을 되돌린다.
- 외부 시세 조회 없이 수동 입력만 전제한다.
