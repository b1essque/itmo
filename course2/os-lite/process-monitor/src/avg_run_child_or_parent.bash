#!/usr/bin/env bash
set -euo pipefail
# ВНИМАНИЕ: строки выше удалять нельзя!

input_file="$1"
output_file="$2"

prev_ppid=""
sum="0.000000"
count=0

while IFS= read -r line
do
    ppid=$(echo "$line" | awk -F'[:=]' '{print $4}')
    art=$(echo "$line" | awk -F'[:=]' '{print $6}')

    if [ -z "$prev_ppid" ]
    then
        prev_ppid="$ppid"
    fi

    if [ "$ppid" = "$prev_ppid" ]
    then
        echo "$line" >> "$output_file"
        sum=$(echo "scale=6; $sum + $art" | bc -l)
        count=$((count + 1))
    else
        if [ "$count" -gt 0 ]
        then
            avg=$(echo "scale=6; $sum / $count" | bc -l)
        else
            avg="0.000000"
        fi
        echo "Average_Running_Children_of_ParentID=$prev_ppid:$avg" >> "$output_file"

        prev_ppid="$ppid"
        sum="$art"
        count=1
        echo "$line" >> "$output_file"
    fi

done < "$input_file"

if [ "$count" -gt 0 ]
then
    avg=$(echo "scale=6; $sum / $count" | bc -l)
else
    avg="0.000000"
fi

echo "Average_Running_Children_of_ParentID=$prev_ppid:$avg" >> "$output_file"
