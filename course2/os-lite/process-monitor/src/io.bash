#!/usr/bin/env bash
# ВНИМАНИЕ: строки выше удалять нельзя!

get_proc() {
    pid=$1
    if [ -r /proc/$pid/io ]
    then
        rchar=$(awk '/^rchar:/ {print $2}' /proc/$pid/io)
        cmd=$(tr '\0' ' ' < /proc/$pid/cmdline)
        echo "$pid $rchar $cmd"
    fi
}

start=$(for pid in $(ls /proc | grep -E '^[0-9]+$')
do
    get_proc "$pid"
done)

sleep 30

for pid in $(ls /proc | grep -E '^[0-9]+$')
do
    end_info=$(get_proc "$pid")
    end_rchar=$(echo "$end_info" | awk '{print $2}')
    end_cmd=$(echo "$end_info" | cut -d' ' -f3-)

    start_rchar=$(echo "$start" | grep "^$pid " | cut -d' ' -f2)
    start_cmd=$(echo "$start" | grep "^$pid " | cut -d' ' -f3-)

    if [ -n "$start_rchar" ]
    then
        rchar_diff=$((end_rchar - start_rchar))
        echo "$pid:$end_cmd:$rchar_diff"
    fi
done | sort -t: -k3 -nr | head -n 3
