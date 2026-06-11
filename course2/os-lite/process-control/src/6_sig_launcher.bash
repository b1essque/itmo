#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

bash "$SCRIPT_DIR/6_sig_receiver.bash" &
RECEIVER_PID=$!

bash "$SCRIPT_DIR/6_sig_sender.bash" "$RECEIVER_PID"
