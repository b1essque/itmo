#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

max_rss=0
max_pid=0

for status_file in /proc/[0-9]*/status
do
    if [[ ! -f "$status_file" ]]
    then
        continue
    fi

    pid=${status_file#"/proc/"}
    pid=${pid%"/status"}
    rss=0

    while IFS=: read -r key value
    do
        if [[ $key != "VmRSS" ]]
        then
            continue
        fi
        rss=${value//[!0-9]/}
        break
    done < "$status_file"

    if [[ -z "$rss" ]]
    then
        continue
    fi

    if [[ "$rss" -gt "$max_rss" ]]
    then
        max_rss=$rss
        max_pid=$pid
    fi
done

echo "$max_pid:$max_rss"
