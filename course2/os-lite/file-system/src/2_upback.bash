#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

BACKUP_ROOT="${BACKUP_ROOT:-$HOME/Backups}"
TARGET_DIR=""
BACKUP_ARG=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --to)
      TARGET_DIR="$2"
      shift 2
      ;;
    *)
      BACKUP_ARG="$1"
      shift
      ;;
  esac
done

if [[ -z "$BACKUP_ARG" ]]; then
  echo "Backup argument not specified" >&2
  exit 1
fi

if [[ -d "$BACKUP_ARG" ]]; then
  BACKUP_DIR="$BACKUP_ARG"
else
  BACKUP_DIR="$BACKUP_ROOT/$BACKUP_ARG"
fi

if [[ ! -d "$BACKUP_DIR" ]]; then
  echo "Backup directory '$BACKUP_DIR' not found" >&2
  exit 1
fi

if [[ -n "$TARGET_DIR" ]]; then
  RESTORE_BASE="${TARGET_DIR%/}"
  mkdir -p "$RESTORE_BASE"
else
  if [[ ! -f "$BACKUP_DIR/.source" ]]; then
    echo "Source directory info not found in backup" >&2
    exit 1
  fi
  RESTORE_BASE="$(cat "$BACKUP_DIR/.source")"
  RESTORE_BASE="${RESTORE_BASE%/}"
  mkdir -p "$RESTORE_BASE"
fi

BACKUP_DIR="$(realpath "$BACKUP_DIR")"

find "$BACKUP_DIR" -type f ! -path "$BACKUP_DIR/.versions/*" -print0 | while IFS= read -r -d '' src_file; do
  rel="${src_file#$BACKUP_DIR/}"
  dest_file="$RESTORE_BASE/$rel"
  mkdir -p "$(dirname "$dest_file")"

  if [[ -e "$dest_file" ]]; then
    echo "File '$dest_file' already exists. Overwrite? [y/n]"
    read -r answer || answer="n"

    case "$answer" in
      y | Y)
        cp -p "$src_file" "$dest_file"
        ;;
      *)
        echo "Skipped '$dest_file'"
        ;;
    esac
  else
    cp -p "$src_file" "$dest_file"
  fi
done
