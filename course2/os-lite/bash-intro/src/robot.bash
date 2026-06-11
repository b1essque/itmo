#!/bin/bash

width=$1
height=$2

x=$(((width + 1) / 2 ))
y=$(((height + 1) / 2 ))

echo "x=$x;y=$y"

while true
do
    read -s -n 1 line
    
    case $line in
        [wW]) ((y++)) ;;
        [sS]) ((y--)) ;;
        [aA]) ((x--)) ;;
        [dD]) ((x++)) ;;
        [qQ]) exit 0 ;;
        *)   
            echo "Error. Use only W,A,S,D for movement or Q for exit"
            continue
    esac
    
    if [[ $x -lt 1 || $x -gt $width || $y -lt 1 || $y -gt $height ]]
    then
        echo "Robot went out of bounds in the position ($x, $y)"
        break
    fi
    
    echo "x=$x;y=$y"
done
