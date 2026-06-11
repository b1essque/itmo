#!/bin/bash

if [ "${PWD}" = "${HOME}" ]
then
    echo "${HOME}"
    exit 0
else
    echo "Error. Script is not running from the home directory" >&2
    exit 1
fi