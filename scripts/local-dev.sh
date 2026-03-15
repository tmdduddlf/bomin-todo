#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SCRIPT_PATH="${ROOT_DIR}/scripts/local-dev.sh"
STATE_DIR="${ROOT_DIR}/backend/target/local-dev"
BACKEND_PORT="${LOCAL_BACKEND_PORT:-8085}"
FRONTEND_PORT="${LOCAL_FRONTEND_PORT:-5175}"
BACKEND_URL="http://127.0.0.1:${BACKEND_PORT}"
FRONTEND_URL="http://127.0.0.1:${FRONTEND_PORT}"
BACKEND_PID_FILE="${STATE_DIR}/backend.pid"
FRONTEND_PID_FILE="${STATE_DIR}/frontend.pid"
WATCHER_PID_FILE="${STATE_DIR}/watcher.pid"
BACKEND_LOG="${STATE_DIR}/backend.log"
FRONTEND_LOG="${STATE_DIR}/frontend.log"
WATCHER_LOG="${STATE_DIR}/watcher.log"
COMMAND="${1:-up}"

mkdir -p "${STATE_DIR}"

read_pid() {
    local pid_file="$1"
    if [[ -f "${pid_file}" ]]; then
        tr -d '[:space:]' <"${pid_file}"
    fi
}

is_running() {
    local pid="$1"
    [[ -n "${pid}" ]] && kill -0 "${pid}" >/dev/null 2>&1
}

clear_pid_file() {
    local pid_file="$1"
    rm -f "${pid_file}"
}

stop_pid_file() {
    local pid_file="$1"
    local pid
    pid="$(read_pid "${pid_file}")"
    if is_running "${pid}"; then
        kill "${pid}" >/dev/null 2>&1 || true
        sleep 1
        if is_running "${pid}"; then
            kill -9 "${pid}" >/dev/null 2>&1 || true
        fi
    fi
    clear_pid_file "${pid_file}"
}

kill_port_listener() {
    local port="$1"
    local pids
    pids="$(lsof -tiTCP:"${port}" -sTCP:LISTEN 2>/dev/null || true)"
    if [[ -n "${pids}" ]]; then
        kill ${pids} >/dev/null 2>&1 || true
        sleep 1
        local remaining
        remaining="$(lsof -tiTCP:"${port}" -sTCP:LISTEN 2>/dev/null || true)"
        if [[ -n "${remaining}" ]]; then
            kill -9 ${remaining} >/dev/null 2>&1 || true
        fi
    fi
}

wait_for_http() {
    local url="$1"
    local name="$2"
    local attempt=0
    while true; do
        local code
        code="$(curl -sS -o /dev/null -w '%{http_code}' "${url}" || true)"
        if [[ "${code}" != "000" ]]; then
            return 0
        fi
        attempt=$((attempt + 1))
        if [[ "${attempt}" -ge 60 ]]; then
            echo "[local-dev] ${name} did not become ready: ${url}" >&2
            exit 1
        fi
        sleep 1
    done
}

backend_signature() {
    (
        cd "${ROOT_DIR}"
        if [[ -f backend/pom.xml ]]; then
            stat -f '%N %m' backend/pom.xml
        fi
        if [[ -d backend/src/main ]]; then
            find backend/src/main -type f | LC_ALL=C sort | while read -r file; do
                stat -f '%N %m' "${file}"
            done
        fi
    ) | shasum | awk '{print $1}'
}

frontend_signature() {
    (
        cd "${ROOT_DIR}"
        if [[ -f frontend/package.json ]]; then
            stat -f '%N %m' frontend/package.json
        fi
        if [[ -f frontend/vite.config.ts ]]; then
            stat -f '%N %m' frontend/vite.config.ts
        fi
    ) | shasum | awk '{print $1}'
}

start_backend() {
    stop_pid_file "${BACKEND_PID_FILE}"
    kill_port_listener "${BACKEND_PORT}"
    nohup bash -lc "cd '${ROOT_DIR}/backend' && exec env SERVER_PORT='${BACKEND_PORT}' ./mvnw -q spring-boot:run" >"${BACKEND_LOG}" 2>&1 &
    echo $! >"${BACKEND_PID_FILE}"
    wait_for_http "${BACKEND_URL}" "backend"
}

start_frontend() {
    stop_pid_file "${FRONTEND_PID_FILE}"
    kill_port_listener "${FRONTEND_PORT}"
    nohup bash -lc "cd '${ROOT_DIR}/frontend' && exec env VITE_API_TARGET='${BACKEND_URL}' npm run dev -- --host 127.0.0.1 --port '${FRONTEND_PORT}'" >"${FRONTEND_LOG}" 2>&1 &
    echo $! >"${FRONTEND_PID_FILE}"
    wait_for_http "${FRONTEND_URL}/premium-calculator-packages" "frontend"
}

start_watcher() {
    stop_pid_file "${WATCHER_PID_FILE}"
    nohup bash -lc "exec '${SCRIPT_PATH}' watch" >"${WATCHER_LOG}" 2>&1 &
    echo $! >"${WATCHER_PID_FILE}"
}

print_status() {
    local backend_pid frontend_pid watcher_pid
    backend_pid="$(read_pid "${BACKEND_PID_FILE}")"
    frontend_pid="$(read_pid "${FRONTEND_PID_FILE}")"
    watcher_pid="$(read_pid "${WATCHER_PID_FILE}")"

    echo "backend: ${BACKEND_URL} pid=${backend_pid:-none} running=$(is_running "${backend_pid}" && echo yes || echo no)"
    echo "frontend: ${FRONTEND_URL} pid=${frontend_pid:-none} running=$(is_running "${frontend_pid}" && echo yes || echo no)"
    echo "watcher: pid=${watcher_pid:-none} running=$(is_running "${watcher_pid}" && echo yes || echo no)"
    echo "logs: ${STATE_DIR}"
}

watch_loop() {
    local last_backend_sig last_frontend_sig
    last_backend_sig="$(backend_signature)"
    last_frontend_sig="$(frontend_signature)"

    while true; do
        sleep 2

        local next_backend_sig next_frontend_sig
        next_backend_sig="$(backend_signature)"
        next_frontend_sig="$(frontend_signature)"

        if [[ "${next_backend_sig}" != "${last_backend_sig}" ]]; then
            last_backend_sig="${next_backend_sig}"
            echo "[local-dev] backend source change detected; restarting backend"
            start_backend
        fi

        if [[ "${next_frontend_sig}" != "${last_frontend_sig}" ]]; then
            last_frontend_sig="${next_frontend_sig}"
            echo "[local-dev] frontend config change detected; restarting frontend"
            start_frontend
        fi
    done
}

case "${COMMAND}" in
    up)
        start_backend
        start_frontend
        start_watcher
        print_status
        ;;
    restart)
        "${SCRIPT_PATH}" stop
        "${SCRIPT_PATH}" up
        ;;
    stop)
        stop_pid_file "${WATCHER_PID_FILE}"
        stop_pid_file "${FRONTEND_PID_FILE}"
        stop_pid_file "${BACKEND_PID_FILE}"
        ;;
    status)
        print_status
        ;;
    watch)
        watch_loop
        ;;
    *)
        echo "usage: scripts/local-dev.sh [up|restart|stop|status]" >&2
        exit 1
        ;;
esac
