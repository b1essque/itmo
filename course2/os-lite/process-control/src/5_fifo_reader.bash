#!/usr/bin/env bash
set -uo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

PIPE="$1"
LOG="data.log"

>"$LOG"

ADD_MODE="+"
MULTIPLY_MODE="*"
MODE="$ADD_MODE"

while IFS= read -r line <"$PIPE"; do

  if [[ "$line" == "STOP" ]]; then
    exit 0
  fi

  if [[ "$line" == "$ADD_MODE" ]]; then
    MODE="$ADD_MODE"
    continue
  elif [[ "$line" == "$MULTIPLY_MODE" ]]; then
    MODE="$MULTIPLY_MODE"
    continue
  fi

  if [[ "$line" =~ ^-?[0-9]+([[:space:]]+-?[0-9]+)*$ ]]; then
    read -a nums <<<"$line"

    if [[ "$MODE" == "$ADD_MODE" ]]; then
      res=0
      for n in "${nums[@]}"; do
        res=$((res + n))
      done
    else
      res=1
      for n in "${nums[@]}"; do
        res=$((res * n))
      done
    fi

    echo "${MODE}:${line}:${res}" >>"$LOG"
  fi
done
