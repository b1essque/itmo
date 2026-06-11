#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

BACKUP_ROOT="${BACKUP_ROOT:-$HOME/Backups}"
LIMIT=""
SORT_MODE=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    -n)
      LIMIT="$2"
      shift 2
      ;;
    -s)
      SORT_MODE="size"
      shift
      ;;
    -t)
      SORT_MODE="date"
      shift
      ;;
    *)
      echo "Invalid option: $1" >&2
      exit 1
      ;;
  esac
done

if [[ ! -d "$BACKUP_ROOT" ]]; then
  echo "No backups found in '$BACKUP_ROOT'"
  exit 0
fi

entries=()
for d in "$BACKUP_ROOT"/*/; do
  name="$(basename "$d")"
  date_part="${name##*-}"
  size=$(du -sb "$d" | cut -f1)
  files=$(find "$d" -type f | wc -l)

  versions=0
  if [[ -d "$d/.versions" ]]; then
    versions=$(find "$d/.versions" -type f | wc -l)
  fi
  entries+=("${name}|${date_part}|${size}|${files}|${versions}")
done

case "$SORT_MODE" in
  size) sort_cmd="sort -t '|' -k3,3nr" ;;
  date) sort_cmd="sort -t '|' -k2,2r" ;;
  *) sort_cmd="sort -t '|' -k1,1" ;;
esac

sorted_entries=()
while IFS= read -r line; do
  sorted_entries+=("$line")
done < <(printf "%s\n" "${entries[@]}" | eval "$sort_cmd")

if [[ -n "$LIMIT" ]]; then
  sorted_entries=("${sorted_entries[@]:0:$LIMIT}")
fi

printf "%s\n" "Backup Name|Date|Size (B)|Files|Versions" | column -t -s '|'

for line in "${sorted_entries[@]}"; do
  IFS='|' read -r name date_part size files versions <<<"$line"
  printf "%s\n" "$name|$date_part|$size|$files|$versions" | column -t -s '|'
done
