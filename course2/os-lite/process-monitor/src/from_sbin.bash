#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

output_file="$1"

pgrep -f "/sbin/" > "$output_file" 

if [ ! -s "$output_file" ]
then
    echo "No processes found with '/sbin/'" >&2
fi