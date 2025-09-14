#!/bin/bash

if [ $# -lt 2 ]; then
    echo "Usage: $0 <interval-seconds> <grep-pattern>"
    exit 1
fi

INTERVAL=$1
shift

while true; do
    docker exec streams curl -s http://localhost:8880/metrics | grep -v '^#' | grep "$@"
    sleep $INTERVAL
done