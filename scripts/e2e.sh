#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERIFY_SCOPE="${1:-smoke}"
BACKEND_PORT="${VERIFY_BACKEND_PORT:-18085}"
FRONTEND_PORT="${VERIFY_FRONTEND_PORT:-15175}"
BACKEND_URL="http://127.0.0.1:${BACKEND_PORT}"
FRONTEND_URL="http://127.0.0.1:${FRONTEND_PORT}"
VERIFY_DIR="${ROOT_DIR}/backend/target/verify"
BACKEND_LOG="${VERIFY_DIR}/backend.log"
FRONTEND_LOG="${VERIFY_DIR}/frontend.log"
BACKEND_PID_FILE="${VERIFY_DIR}/backend.pid"
FRONTEND_PID_FILE="${VERIFY_DIR}/frontend.pid"
QA_DB_PATH="${VERIFY_DIR}/qa-db"

mkdir -p "${VERIFY_DIR}"

cleanup() {
    if [[ -f "${FRONTEND_PID_FILE}" ]]; then
        kill "$(cat "${FRONTEND_PID_FILE}")" >/dev/null 2>&1 || true
        rm -f "${FRONTEND_PID_FILE}"
    fi
    if [[ -f "${BACKEND_PID_FILE}" ]]; then
        kill "$(cat "${BACKEND_PID_FILE}")" >/dev/null 2>&1 || true
        rm -f "${BACKEND_PID_FILE}"
    fi
}

wait_for_url() {
    local url="$1"
    local name="$2"
    local attempt=0

    until curl -fsS "${url}" >/dev/null 2>&1; do
        attempt=$((attempt + 1))
        if [[ "${attempt}" -ge 60 ]]; then
            echo "[e2e] ${name} did not become ready: ${url}" >&2
            exit 1
        fi
        sleep 2
    done
}

run_playwright() {
    local scope="$1"

    case "${scope}" in
        smoke)
            (cd "${ROOT_DIR}/frontend" && PLAYWRIGHT_BASE_URL="${FRONTEND_URL}" PLAYWRIGHT_HEADLESS="false" npx playwright test)
            ;;
        dashboard)
            (cd "${ROOT_DIR}/frontend" && PLAYWRIGHT_BASE_URL="${FRONTEND_URL}" PLAYWRIGHT_HEADLESS="false" npx playwright test tests/qa/dashboard.spec.ts)
            ;;
        premium-calculator)
            (cd "${ROOT_DIR}/frontend" && PLAYWRIGHT_BASE_URL="${FRONTEND_URL}" PLAYWRIGHT_HEADLESS="false" npx playwright test tests/qa/premium-calculator.spec.ts)
            ;;
        insta-lab)
            (cd "${ROOT_DIR}/frontend" && PLAYWRIGHT_BASE_URL="${FRONTEND_URL}" PLAYWRIGHT_HEADLESS="false" npx playwright test tests/qa/insta-lab.spec.ts)
            ;;
        *)
            echo "[e2e] unsupported scope: ${scope}" >&2
            echo "[e2e] supported scopes: smoke | dashboard | premium-calculator | insta-lab" >&2
            exit 1
            ;;
    esac
}

trap cleanup EXIT

echo "[e2e] playwright browser install"
(cd "${ROOT_DIR}/frontend" && npx playwright install chromium)

echo "[e2e] start backend on ${BACKEND_PORT}"
(
    cd "${ROOT_DIR}/backend"
    SERVER_PORT="${BACKEND_PORT}" \
    SPRING_DATASOURCE_URL="jdbc:h2:file:${QA_DB_PATH};MODE=Oracle" \
    ./mvnw -q spring-boot:run >"${BACKEND_LOG}" 2>&1 &
    echo $! >"${BACKEND_PID_FILE}"
)
wait_for_url "${BACKEND_URL}/api/premium-calculator/config" "backend"

echo "[e2e] start frontend on ${FRONTEND_PORT}"
(
    cd "${ROOT_DIR}/frontend"
    VITE_PORT="${FRONTEND_PORT}" \
    VITE_API_TARGET="${BACKEND_URL}" \
    npm run dev -- --host 127.0.0.1 >"${FRONTEND_LOG}" 2>&1 &
    echo $! >"${FRONTEND_PID_FILE}"
)
wait_for_url "${FRONTEND_URL}/login" "frontend"

echo "[e2e] playwright qa (${VERIFY_SCOPE})"
run_playwright "${VERIFY_SCOPE}"

echo "✅ e2e.sh PASSED"
