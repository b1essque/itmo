#!/usr/bin/env bash

N=$1
K=30
LOG="report_new.log"

>"$LOG"

for ((i = 1; i <= K; i++)); do
  ./newmem.bash "$N" &
  sleep 1
done

wait

COUNT=$(wc -l <"$LOG")
if [[ $COUNT -eq $K ]]; then
  echo "All $K processes completed successfully"
else
  echo "Only $COUNT of $K processes have completed"
fi
