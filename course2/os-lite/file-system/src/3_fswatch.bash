#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

if [[ $# -lt 1 ]]; then
  echo "No arguments provided" >&2
  exit 1
fi

watch_dir="$1"
output_file="${2:-}"

if [[ ! -d "$watch_dir" ]]; then
  echo "Directory '$watch_dir' does not exist" >&2
  exit 1
fi

if [[ -n "$output_file" ]]; then
  if ! touch "$output_file"; then
    echo "Cannot write to output file '$output_file'" >&2
    exit 1
  fi
fi

inotifywait -m -q --format '%w%f %e' "$watch_dir" | while IFS= read -r line; do
  event="${line##* }"
  path="${line% *}"

  timestamp=$(date +"%Y-%m-%d %H:%M:%S")
  output="[$timestamp] $path $event"

  if [[ -n "$output_file" ]]; then
    echo "$output" >>"$output_file"
  else
    echo "$output"
  fi
done
