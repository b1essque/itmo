#!/bin/bash

while true
do
	read -r line
	
	if [ "$line" = "q" ] 
    then
        break
    fi
    
    length=${#line}
    
    if [[ "$line" =~ ^[[:alpha:]]+$ ]]
    then
        is_letters=true
    else
        is_letters=false
    fi
    
    printf '%s\n%s\n' "$length" "$is_letters"
    
done