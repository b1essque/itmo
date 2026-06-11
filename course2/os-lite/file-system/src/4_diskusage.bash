#!/usr/bin/env bash
set -uo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

if [[ $# -ne 1 ]]; then
  echo "Directory path must be specified" >&2
  exit 1
fi

DIR="$1"

if [[ ! -d "$DIR" ]]; then
  echo "Directory does not exist: $DIR" >&2
  exit 1
fi

NOW=$(date '+%Y-%m-%d %H:%M:%S')

FILE_COUNT=$(find "$DIR" -type f | wc -l)

get_size() {
  stat -c "%s" "$1"
}

sum_size() {
  pattern="$1"
  sum=0
  while IFS= read -r -d '' f; do
    size=$(get_size "$f")
    sum=$((sum + size))
  done < <(find "$DIR" -type f -name "$pattern" -print0)
  echo "$sum"
}

TOP10=$(
  find "$DIR" -type f -print0 |
    while IFS= read -r -d '' f; do
      size=$(get_size "$f")
      printf '%s|%s\n' "$size" "$f"
    done |
    sort -nr -t'|' -k1 | head -n 10
)

LOGS_SIZE=$(sum_size "*.log")
TEMP_SIZE=$(sum_size "*.tmp")
HIDDEN_SIZE=$(sum_size ".*")

TOTAL_SIZE=0
while IFS= read -r -d '' f; do
  size=$(get_size "$f")
  TOTAL_SIZE=$((TOTAL_SIZE + size))
done < <(find "$DIR" -type f -print0)

echo "=== Disk Report | $NOW ==="
echo "Files: $FILE_COUNT"
echo "Top-10:"
i=1
while IFS='|' read -r sz path; do
  echo "  $i. $path ($sz B)"
  ((i++))
done <<<"$TOP10"
echo "Logs: $LOGS_SIZE B"
echo "Temp: $TEMP_SIZE B"
echo "Hidden: $HIDDEN_SIZE B"
echo "--------------------------------------"
echo "Total: $TOTAL_SIZE B"
echo "======================================"
