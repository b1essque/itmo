#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

output_file="$1"

processes=$(ps -u "$USER" -o pid,comm --no-headers | awk '{print $1 ":" $2}')

if [ -z "$processes" ]
then
    echo "0" > "$output_file"
    exit 0
fi

count=$(echo "$processes" | wc -l)

echo "$count" > "$output_file"
echo "$processes" >> "$output_file"