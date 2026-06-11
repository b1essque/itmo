#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

TRASH_DIR="$HOME/.trash"
LOG_FILE="$HOME/.trash.log"
VERBOSE=false
PROMPT=false

while [ $# -gt 0 ]; do
  case $1 in
    -v)
      VERBOSE=true
      shift
      ;;
    -p)
      PROMPT=true
      shift
      ;;
    -*)
      echo "Invalid option: $1" >&2
      exit 1
      ;;
    *) break ;;
  esac
done

if [ $# -eq 0 ]; then
  echo "No files provided" >&2
  exit 1
fi

if [ ! -d "$TRASH_DIR" ]; then
  mkdir "$TRASH_DIR"
fi

if [ ! -f "$LOG_FILE" ]; then
  echo "Creating file: $LOG_FILE"
  touch "$LOG_FILE"
fi

for file in "$@"; do
  if [ ! -f "$file" ]; then
    echo "Skipping non-regular file: $file" >&2
    continue
  fi

  if $PROMPT; then
    read -rp "Remove '$file'? [y/n] " confirm
    if [[ ! "$confirm" =~ ^[yY] ]]; then
      continue
    fi
  fi

  inode=$(stat -c %i "$file")
  size=$(stat -c %s "$file")
  timestamp=$(date '+%Y-%m-%d_%H-%M-%S')
  base=$(echo "$(basename "$file")" | tr '@' '_')
  link_name="${base}@${timestamp}@${inode}"

  if ! ln "$file" "$TRASH_DIR/$link_name"; then
    echo "Failed to create hard link for $file" >&2
    continue
  fi

  if ! rm -f "$file"; then
    rm -f "$TRASH_DIR/$link_name"
    echo "Failed to remove original: $file" >&2
    continue
  fi

  printf "%s | %s | %s | %s | %s\n" "$file" "$link_name" "$inode" "$size" "$timestamp" >>"$LOG_FILE"
  if $VERBOSE; then
    echo "Moved '$file' to trash as '$link_name'"
  fi
done
