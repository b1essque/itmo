#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

X=$1
TARGET=$2

RUN_TIME="now + $X minutes"
echo "bash $(realpath "$TARGET")" | at "$RUN_TIME"
