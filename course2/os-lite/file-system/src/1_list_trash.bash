#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

LOG_FILE="$HOME/.trash.log"
SORT_MODE=""
GREP_PATTERN=""
LIMIT=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    -s)
      SORT_MODE="size"
      shift
      ;;
    -t)
      SORT_MODE="time"
      shift
      ;;
    -n)
      LIMIT="$2"
      shift 2
      ;;
    --grep)
      GREP_PATTERN="$2"
      shift 2
      ;;
    *)
      echo "Invalid option: $1" >&2
      exit 1
      ;;
  esac
done

entries=()
while IFS= read -r line; do
  if [[ -n "$line" ]]; then
    entries+=("$line")
  fi
done <"$LOG_FILE"

if [[ -n "$GREP_PATTERN" ]]; then
  grep_entries=()
  for e in "${entries[@]}"; do
    if echo "$e" | grep -qi "$GREP_PATTERN"; then
      grep_entries+=("$e")
    fi
  done
  entries=("${grep_entries[@]}")
fi

case "$SORT_MODE" in
  size)
    entries=($(printf "%s\n" "${entries[@]}" | sort -t '|' -k4,4nr))
    ;;
  time)
    entries=($(printf "%s\n" "${entries[@]}" | sort -t '|' -k5,5r))
    ;;
  *) ;;
esac

if [[ -n "$LIMIT" ]]; then
  entries=("${entries[@]:0:$LIMIT}")
fi

printf "%s\n" "Original Path|Trash Name|Inode|Size|Deletion Time" | column -t -s '|'

for entry in "${entries[@]}"; do
  IFS='|' read -r path link inode size timestamp <<<"$entry"
  printf "%s\n" "$path|$link|$inode|$size|$timestamp" | column -t -s '|'
done
