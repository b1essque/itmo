#!/usr/bin/env bash
set -uo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

PIPE="$1"

while IFS= read -r line; do
  echo "$line" >"$PIPE"
done
