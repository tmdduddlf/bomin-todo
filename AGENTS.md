# AGENTS

## Verification commands (detected)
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
