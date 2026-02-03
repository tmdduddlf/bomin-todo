#!/usr/bin/env bash
set -euo pipefail

WSL_IP="$(hostname -I | awk '{print $1}')"
if [[ -z "${WSL_IP}" ]]; then
  echo "WSL IP not found. Run: hostname -I" >&2
  exit 1
fi

cat <<EOF
Run in Windows PowerShell (Admin):

netsh interface portproxy show all
netsh interface portproxy delete v4tov4 listenaddress=0.0.0.0 listenport=5175
netsh interface portproxy delete v4tov4 listenaddress=0.0.0.0 listenport=8085

netsh interface portproxy add v4tov4 listenaddress=0.0.0.0 listenport=5175 connectaddress=${WSL_IP} connectport=5175
netsh interface portproxy add v4tov4 listenaddress=0.0.0.0 listenport=8085 connectaddress=${WSL_IP} connectport=8085

netsh advfirewall firewall add rule name="Allow 5175" dir=in action=allow protocol=TCP localport=5175
netsh advfirewall firewall add rule name="Allow 8085" dir=in action=allow protocol=TCP localport=8085
EOF
