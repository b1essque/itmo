#!/usr/bin/env bash

K=30
LOG="report_find.log"
NEWMEM="./newmem.bash"

MIN=7000000
MAX=7200000
STEP=10000

N=$MAX
while ((N >= MIN)); do
  echo -n "Check N = $(printf "%'d" $N) "
  sleep 6
  >"$LOG"

  for ((i = 1; i <= K; i++)); do
    "$NEWMEM" "$N" >>"$LOG" &
    sleep 1
  done

  wait

  COUNT=$(wc -l <"$LOG")
  if [[ $COUNT -eq $K ]]; then
    echo "Max N: $(printf "%'d" $N)"
    exit 0
  else
    echo "Error(records: $COUNT)"
  fi
  ((N -= STEP))
done

exit 1
