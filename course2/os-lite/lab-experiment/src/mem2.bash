#!/usr/bin/env bash

>report2_2.log
array=()
step=0

while true; do
  array+=(1 2 3 4 5 6 7 8 9 10)
  ((step++))
  if ((step % 100000 == 0)); then
    echo "${#array[@]}" >>report2_2.log
  fi
done
