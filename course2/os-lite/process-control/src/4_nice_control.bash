#!/usr/bin/env bash
set -uo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

TARGET=$1
N1=$2
N2=$3
N3=$4
LOG=$5

get_cpu() {
  pid=$1
  cpu=$(ps -p "$pid" -o %cpu=)
  printf "%.0f" "$cpu"
}

nice -n "$N1" bash "$TARGET" &
P1=$!

nice -n "$N2" bash "$TARGET" &
P2=$!

nice -n "$N3" bash "$TARGET" &
P3=$!

echo "$P1 $P2 $P3"

SECONDS=0
>"$LOG"

while [ $SECONDS -lt 30 ]; do
  TS=$(date +%s)

  cpu1=$(get_cpu "$P1")
  cpu2=$(get_cpu "$P2")
  cpu3=$(get_cpu "$P3")

  C1=${cpu1:-0}
  C2=${cpu2:-0}
  C3=${cpu3:-0}

  echo "$TS:$P1:$N1:$C1:$P2:$N2:$C2:$P3:$N3:$C3" >>"$LOG"

  if [ $SECONDS -eq 15 ]; then
    pids=($P1 $P2 $P3)
    cpus=($C1 $C2 $C3)

    maxidx=0
    minidx=0

    for i in 1 2; do
      if [ ${cpus[i]} -gt ${cpus[maxidx]} ]; then
        maxidx=$i
      fi
      if [ ${cpus[i]} -lt ${cpus[minidx]} ]; then
        minidx=$i
      fi
    done

    renice +10 "${pids[maxidx]}"
    renice -10 "${pids[minidx]}"
  fi

  sleep 5
done

kill $P1 $P2 $P3
