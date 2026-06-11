#!/usr/bin/env bash
set -uo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

PIPE="pipe"

if [[ ! -p "$PIPE" ]]; then
  mkfifo "$PIPE"
fi

bash "$SCRIPT_DIR/5_fifo_reader.bash" "$PIPE" &
bash "$SCRIPT_DIR/5_fifo_writer.bash" "$PIPE"

rm -f "$PIPE"
