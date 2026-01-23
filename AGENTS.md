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
