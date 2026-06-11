#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

PID=$1
REPORT_FILE=$2
CLK_TCK=$(getconf CLK_TCK)

>"$REPORT_FILE"
declare -a cpu_times=()

while [ -d "/proc/$PID" ]; do
  stat=$(cat /proc/$PID/stat)
  stat_array=($stat)
  utime=${stat_array[13]}
  stime=${stat_array[14]}
  rss=${stat_array[23]}

  cpu_time=$((utime + stime))
  timestamp=$(date +%s)
  echo "${timestamp}:${cpu_time}:${rss}" >>"$REPORT_FILE"

  cpu_times+=($cpu_time)

  if [ ${#cpu_times[@]} -gt 5 ]; then
    last_index=$((${#cpu_times[@]} - 1))
    cpu_diff=$((${cpu_times[last_index]} - ${cpu_times[0]}))
    if [ "$cpu_diff" -gt $CLK_TCK ]; then
      kill -SIGSTOP "$PID"
      sleep 4
      kill -SIGCONT "$PID"
    fi
    cpu_times=("${cpu_times[@]:1}")
  fi
  sleep 1
done
