#!/bin/bash -x
USE_CASE=$1
FOLDER=$2

if [[ -z "$USE_CASE" ]]; then
    USE_CASE="default"
fi

echo "Using use case: $USE_CASE"

if [ -z "$FOLDER" ]
then
    for folder in $(ls -d etc/$USE_CASE/data/*/); do
        SCHEMA=`cat $folder/schema.json`

        PRODUCER_CMD="kafka-avro-console-producer"
        if [[ -f "$folder/format.txt" ]]; then
            FORMAT=`cat $folder/format.txt`
            if [[ "$FORMAT" == "JSON" ]]; then
                PRODUCER_CMD="kafka-json-schema-console-producer"
            fi
        fi

        TOPIC=`basename $folder`
        tmpfile=$(mktemp /tmp/records.XXXXXX)
        
        TOKEN=$(uuidgen)
        cat $folder/data.json | sed s/TOKEN/${TOKEN}/g > $tmpfile
        docker exec -i schema-registry $PRODUCER_CMD --broker-list kafka:9092 --topic $TOPIC --property "parse.key=true" --property "key.separator=:" --property key.serializer=org.apache.kafka.common.serialization.StringSerializer --property value.schema="$SCHEMA" < $tmpfile
    done
else
    SCHEMA=`cat etc/$USE_CASE/data/$FOLDER/schema.json`

    PRODUCER_CMD="kafka-avro-console-producer"
    if [[ -f "etc/$USE_CASE/data/$FOLDER/format.txt" ]]; then
        FORMAT=`cat etc/$USE_CASE/data/$FOLDER/format.txt`
        if [[ "$FORMAT" == "JSON" ]]; then
            PRODUCER_CMD="kafka-json-schema-console-producer"
        fi
    fi

    TOKEN=$(uuidgen)
    tmpfile=$(mktemp /tmp/records.XXXXXX)
    cat etc/$USE_CASE/data/$FOLDER/data.json | sed s/TOKEN/${TOKEN}/g > $tmpfile

    docker exec -i schema-registry $PRODUCER_CMD --broker-list kafka:9092 --topic $FOLDER --property "parse.key=true" --property "key.separator=:" --property key.serializer=org.apache.kafka.common.serialization.StringSerializer --property value.schema="$SCHEMA" < $tmpfile
fi
