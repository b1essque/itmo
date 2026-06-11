#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

output_file="$1"

for pid_dir in /proc/[0-9]*/
do
    pid=$(basename "$pid_dir")
    
    if [ -f "${pid_dir}status" ] && [ -f "${pid_dir}sched" ]
    then
        ppid=$(awk '/^PPid:/ {print $2}' "${pid_dir}status")
        sum_exec_runtime=$(awk '/^sum_exec_runtime/ {print $2}' "${pid_dir}sched")
        nr_switches=$(awk '/^nr_switches/ {print $2}' "${pid_dir}sched")
        
        if [[ -n "$ppid" && "$sum_exec_runtime" =~ ^[0-9]+$ && "$nr_switches" =~ ^[0-9]+$ && "$nr_switches" -ne 0 ]]
        then
            avg_time=$(echo "scale=6; $sum_exec_runtime / $nr_switches" | bc -l)
        else
            avg_time="0.000000"
        fi
    else
        ppid=0
        avg_time="0.000000"
    fi

    echo "ProcessID=$pid:Parent_ProcessID=$ppid:Average_Running_Time=$avg_time"
done | sort -t: -k2 -n > "$output_file"