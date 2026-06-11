#!/usr/bin/env bash

x=0
while :; do
  x=$((x + 1))
  if [ "$x" -gt 1000000 ]; then
    x=0
  fi
done
