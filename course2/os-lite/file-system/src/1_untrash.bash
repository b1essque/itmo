#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

TRASH_DIR="$HOME/.trash"
LOG_FILE="$HOME/.trash.log"
MODE="ignore"
TO_DIR=""
PATTERN=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --ignore)
      MODE="ignore"
      shift
      ;;
    --overwrite)
      MODE="overwrite"
      shift
      ;;
    --unique)
      MODE="unique"
      shift
      ;;
    --to)
      TO_DIR="$2"
      shift 2
      ;;
    *)
      PATTERN="$1"
      shift
      ;;
  esac
done

if [ -z "$PATTERN" ]; then
  echo "No file pattern specified" >&2
  exit 1
fi

if [ ! -d "$TRASH_DIR" ]; then
  echo "Trash directory '$TRASH_DIR' not found" >&2
  exit 1
fi

if [ ! -f "$LOG_FILE" ]; then
  echo "Trash is empty"
  exit 0
fi

matches=()
while IFS= read -r line; do
  if [ -z "$line" ]; then
    continue
  fi
  IFS='|' read -r orig_path link_name timestamp <<<"$line"

  orig_path="${orig_path# }"
  orig_path="${orig_path% }"
  link_name="${link_name# }"
  link_name="${link_name% }"
  timestamp="${timestamp# }"
  timestamp="${timestamp% }"

  if [[ "$orig_path" == $PATTERN ]]; then
    matches+=("$orig_path|$link_name|$timestamp")
  fi
done <"$LOG_FILE"

if [ ${#matches[@]} -eq 0 ]; then
  echo "No matching files found in trash"
  exit 0
fi

for match in "${matches[@]}"; do
  IFS='|' read -r orig_path link_name timestamp <<<"$match"
  echo "Found: $orig_path (deleted at $timestamp)"
  read -rp "Restore? [y/n] " confirm
  if [[ ! "$confirm" =~ ^[yY] ]]; then
    continue
  fi

  if [ -n "$TO_DIR" ]; then
    target_dir="$TO_DIR"
    mkdir -p "$target_dir"
  else
    target_dir=$(dirname "$orig_path")
    if [ ! -d "$target_dir" ]; then
      target_dir="$HOME/restore-lost"
      mkdir -p "$target_dir"
    fi
  fi

  base=$(basename "$orig_path")
  target_path="$target_dir/$base"
  trash_file="$TRASH_DIR/$link_name"

  if [ -e "$target_path" ]; then
    case "$MODE" in
      ignore)
        echo "File exists: $target_path (skipped due to --ignore)"
        continue
        ;;
      overwrite)
        rm -f "$target_path"
        ;;
      unique)
        ext="${base##*.}"
        name="${base%.*}"
        if [ "$ext" = "$base" ]; then
          ext=""
        fi
        suffix=1
        while [ -e "$target_dir/$name($suffix)${ext:+.$ext}" ]; do
          suffix=$((suffix + 1))
        done
        target_path="$target_dir/$name($suffix)${ext:+.$ext}"
        ;;
    esac
  fi

  if cp "$trash_file" "$target_path"; then
    if rm -f "$trash_file"; then
      echo "Restored to: $target_path"
      new_log=$(grep -vF " $link_name " "$LOG_FILE")
      printf "%s\n" "$new_log" >"$LOG_FILE"
    else
      echo "Failed to restore $target_path" >&2
    fi
  fi
done
