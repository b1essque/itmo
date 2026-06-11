#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

x=1
signals=()

process_signal() {
  case "$1" in
    USR1)
      x=$((x + 2))
      ;;
    USR2)
      x=$((x * 2))
      ;;
    TERM)
      exit 0
      ;;
  esac
  echo "$x"
}

trap 'signals+=("USR1")' USR1
trap 'signals+=("USR2")' USR2
trap 'signals+=("TERM")' TERM

while true; do
  if ((${#signals[@]} > 0)); then
    sig="${signals[0]}"
    signals=("${signals[@]:1}")
    process_signal "$sig"
  else
    sleep 0.1
  fi
done
