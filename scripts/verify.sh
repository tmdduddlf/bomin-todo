#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERIFY_SCOPE="${1:-smoke}"

echo "==> [1/4] Frontend domain test"
node "${ROOT_DIR}/frontend/tests/orderCalculator.test.js"

echo "==> [2/4] Frontend build + typecheck"
cd "${ROOT_DIR}/frontend"
npx vue-tsc --noEmit
npm run build

echo "==> [3/4] Backend tests"
cd "${ROOT_DIR}/backend"
./mvnw test -q

echo "==> [4/4] E2E (Playwright) via scripts/e2e.sh"
cd "${ROOT_DIR}"
"${ROOT_DIR}/scripts/e2e.sh" "${VERIFY_SCOPE}"

echo "✅ verify.sh PASSED"
