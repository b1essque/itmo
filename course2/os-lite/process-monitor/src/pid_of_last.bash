#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

ps -eo pid --sort=start_time | tail -1 | awk '{print $1}'