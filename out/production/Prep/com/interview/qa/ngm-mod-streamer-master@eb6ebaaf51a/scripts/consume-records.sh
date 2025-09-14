#!/bin/bash
TOPIC=$1

if [[ -z "$TOPIC" ]]; then
    echo "No topic defined! Use ./script/consume-records.sh <topic>" >&2
    exit 1
fi

echo "Listening to topic=$TOPIC"

./scripts/query-records.sh --bootstrap-server kafka:9092 \
                           --schema-registry http://schema-registry:8081 \
                           --topic $TOPIC
