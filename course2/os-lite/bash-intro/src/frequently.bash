#!/bin/bash

man bash | tr -c '[:alnum:]' '\n' | awk 'length >=4' | sort | uniq -c | sort -rn | head -3 | awk '{print $2}'
