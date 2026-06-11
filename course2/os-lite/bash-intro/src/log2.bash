#!/bin/bash

grep "(WW)" /var/log/Xorg.0.log | sed 's/(WW)/Warning:/' >> X_info_warn.log

grep "(II)" /var/log/Xorg.0.log | sed 's/(II)/Information:/' >> X_info.log

cat X_info.log