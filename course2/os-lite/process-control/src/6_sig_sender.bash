#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

PID="$1"

ADD_OPERATOR="+"
MULTIPLY_OPERATOR="*"

while IFS= read -r line; do
  case "$line" in
    "$ADD_OPERATOR")
      kill -USR1 "$PID"
      ;;
    "$MULTIPLY_OPERATOR")
      kill -USR2 "$PID"
      ;;
    "TERM")
      kill -TERM "$PID"
      ;;
  esac
  sleep 1
done
