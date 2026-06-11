#!/bin/bash

grep -R -h -E -o "[a-zA-Z.+-]+@[a-zA-Z-]+\.[a-zA-Z.-]+" /etc/ | sort | uniq | tr '\n' ',' > etc_emails.lst
