#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

CHECK=0
COMPRESS=0
SRC_DIR=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --check)
      CHECK=1
      shift
      ;;
    --compress)
      COMPRESS=1
      shift
      ;;
    *)
      SRC_DIR="$1"
      shift
      ;;
  esac
done

if [[ ! -d "$SRC_DIR" ]]; then
  echo "Directory '$SRC_DIR' not found" >&2
  exit 1
fi

SRC_DIR="$(realpath "$SRC_DIR")"
BACKUP_ROOT="${BACKUP_ROOT:-$HOME/Backups}"
TODAY="$(date +%F)"
DIR_NAME="$(basename "$SRC_DIR")"
BACKUP_DIR="$BACKUP_ROOT/${DIR_NAME}-${TODAY}"

if [[ "$CHECK" -eq 0 ]]; then
  mkdir -p "$BACKUP_DIR"
  if [[ ! -f "$BACKUP_DIR/.source" ]]; then
    echo "$SRC_DIR" >"$BACKUP_DIR/.source"
  fi
fi

new_list=""
updated_list=""
skipped_list=""
changed_list=""
unchanged_list=""
new_check_list=""

new_count=0
updated_count=0
skipped_count=0

while IFS= read -r -d '' src_file; do
  rel_path="${src_file#$SRC_DIR/}"
  dest_file="$BACKUP_DIR/$rel_path"

  if [[ ! -e "$dest_file" ]]; then
    if [[ "$CHECK" -eq 0 ]]; then
      mkdir -p "$(dirname "$dest_file")"
      cp -p "$src_file" "$dest_file"
      new_list="${new_list:+$new_list,}$rel_path"
      new_count=$((new_count + 1))
    else
      new_check_list="${new_check_list:+$new_check_list,}$rel_path"
    fi
    continue
  fi

  src_stats=$(stat -c '%i %Y %s' "$src_file")
  dest_stats=$(stat -c '%i %Y %s' "$dest_file")

  read -r src_inode src_mtime src_size <<<"$src_stats"
  read -r dest_inode dest_mtime dest_size <<<"$dest_stats"

  changed=1
  if [[ "$src_inode" -eq "$dest_inode" ]]; then
    changed=0
  elif [[ "$src_mtime" -eq "$dest_mtime" && "$src_size" -eq "$dest_size" ]]; then
    changed=0
  fi

  if [[ "$changed" -eq 0 ]]; then
    if [[ "$CHECK" -eq 1 ]]; then
      unchanged_list="${unchanged_list:+$unchanged_list,}$rel_path"
    else
      skipped_list="${skipped_list:+$skipped_list,}$rel_path"
      skipped_count=$((skipped_count + 1))
    fi
  else
    if [[ "$CHECK" -eq 0 ]]; then
      ts="$(date +%F_%H-%M-%S)"
      versions_dir="$BACKUP_DIR/.versions"
      ver_path="$versions_dir/${rel_path}@${ts}"

      mkdir -p "$(dirname "$ver_path")"
      mv "$dest_file" "$ver_path"
      cp -p "$src_file" "$dest_file"

      updated_list="${updated_list:+$updated_list,}$rel_path"
      updated_count=$((updated_count + 1))
    else
      changed_list="${changed_list:+$changed_list,}$rel_path"
    fi
  fi

done < <(find "$SRC_DIR" -type f -print0)

if [[ "$CHECK" -eq 1 ]]; then
  echo "Changed: $changed_list"
  echo "New: $new_check_list"
  echo "Unchanged: $unchanged_list"
  exit 0
fi

echo "=== Backup | $TODAY ==="
echo "New: $new_list"
echo "Updated: $updated_list"
echo "Skipped: $skipped_list"
echo "---------------------------"
echo "Summary: added $new_count, updated $updated_count, skipped $skipped_count"
echo "==========================="

if [[ "$COMPRESS" -eq 1 ]] && [[ -d "$BACKUP_DIR/.versions" ]]; then
  ARCHIVE_PATH="$BACKUP_DIR/versions.tar.gz"
  VERSIONS_PATH="$BACKUP_DIR/.versions"
  tar -czf "$ARCHIVE_PATH" -C "$BACKUP_DIR" .versions
  if [ $? -eq 0 ]; then
    rm -rf "$VERSIONS_PATH"
  fi
fi
