#!/usr/bin/env bash

N=$1
array=()
step=0

while true; do
  array+=(1 2 3 4 5 6 7 8 9 10)
  ((step++))
  if ((${#array[@]} >= N)); then
    echo "OK: PID=$$, elements=${#array[@]}, N=$N"
    exit 0
  fi
done
