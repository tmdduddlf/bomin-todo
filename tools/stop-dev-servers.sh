#!/usr/bin/env bash
set -euo pipefail

root_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

kill_pid_file() {
  local pid_file="$1"
  if [[ -f "$pid_file" ]]; then
    local pid
    pid="$(cat "$pid_file" || true)"
    if [[ -n "${pid:-}" ]]; then
      kill "$pid" 2>/dev/null || true
      sleep 0.5
      kill -9 "$pid" 2>/dev/null || true
    fi
    rm -f "$pid_file"
  fi
}

kill_pid_file "$root_dir/backend-dev.pid"
kill_pid_file "$root_dir/frontend-dev.pid"

for port in 8085 5175; do
  pids=$(ss -lntp 2>/dev/null | awk -v p=":${port}" '$4 ~ p {print}' | awk -F'pid=' '{print $2}' | awk -F',' '{print $1}')
  for pid in $pids; do
    if [[ -n "${pid:-}" ]]; then
      kill "$pid" 2>/dev/null || true
      sleep 0.5
      kill -9 "$pid" 2>/dev/null || true
    fi
  done
done

echo "Stopped dev servers on ports 8085 and 5175."
