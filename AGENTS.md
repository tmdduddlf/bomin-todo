# AGENTS

## Verification commands (detected)
- `./scripts/verify.sh`
- `./scripts/e2e.sh`
- `node frontend/tests/orderCalculator.test.js`
- `cd frontend && npm run build`
- `cd backend && ./mvnw test`

## Principles
- Minimal change only; avoid refactors unrelated to the goal.
- Tests first (TDD): add failing tests before implementation.
- Keep docs updated: `SPEC.md`, `ASSUMPTIONS.md`, `QUESTIONS.md`.
- Java coding style: Use Java 17 as the baseline.
  - Lambdas/streams/records/`var`/`Optional` are allowed when they improve clarity.
  - Prefer readable, maintainable constructs over cleverness.
  - Keep changes minimal and add brief, clear comments when logic is not obvious.

## Additional Requirements
- Before any code changes, run LSP-style diagnostics (TypeScript via `vue-tsc` for frontend, `mvnw` checks for backend as required) and note the results; rerun them after you finish and confirm no errors.
- Plan and document any UI event impact in a “UI event checklist” that lists each user-triggered event (click/input/submit/route change/stream start-stop/etc.), the expected outcome, and the actual result observed during verification; if you couldn’t trigger an event due to environment constraints, state that explicitly along with the reasoning.
- Keep these diagnostics and the event checklist in mind while coding and verify the expected behavior by exercising the events after changes; if something regresses, fix it and repeat the diagnostics/checklist until everything passes.
- UI 변경이나 사용자 플로우 변경이 있으면 `./scripts/verify.sh`의 Playwright QA도 함께 돌려 실제 브라우저 기준으로 확인한다.

## 디자인
- 네오브루탈 스타일 학습해서 디자인 적용 해줘

## 요구사항 기획
- 기본적으로 상세한 리서칭을 해줘. 전년도부 올해까지의 가장 저명한 논문을 뒤져서 어떤것을 적용하면 지시자를 만족시킬지 고민해서 기획해줘.

## UI/UX 그라운드룰 (필수)
- 내가 사용자라고 가정하고, 등록/수정/조회가 가장 편한 흐름을 우선 결정한다.
- 인스타그램처럼 선진 서비스의 상용 UI 패턴을 상시 참고하고, 그 기준에 맞춰 개선한다.
