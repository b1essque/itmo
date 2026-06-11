#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

TARGET="$1"
ABS_PATH=$(realpath "$TARGET")
DAY_OF_WEEK=3

echo "*/5 * * * $DAY_OF_WEEK $ABS_PATH" | crontab -
