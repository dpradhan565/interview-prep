#!/bin/bash -e
USE_CASE=$1

if [[ -z "$USE_CASE" ]]; then
    USE_CASE="default"
fi

echo "Using use case: $USE_CASE"

if [[ -f etc/$USE_CASE/topics ]]; then
    while read -r line; do
        TOPIC_NAME=$(echo $line | awk -F',' '{print $1}')
        TOPIC_PARTITIONS=$(echo $line | awk -F',' '{print $2}')
        echo "Creating topic! name=$TOPIC_NAME partitions=$TOPIC_PARTITIONS"
        docker exec kafka kafka-topics --create --zookeeper zookeeper:2181 --if-not-exists --replication-factor 1 --partitions $TOPIC_PARTITIONS --topic $TOPIC_NAME
    done < etc/$USE_CASE/topics
fi

echo "Removing old stream files..."
rm -f docker/streams/{package/*,etc-files/*,home-files/*}

echo "Copying streamer jars...."
cp package/target/streamer-package-*.tar.gz                     docker/streams/package/

YAMLS=`ls etc/$USE_CASE/*.yaml 2> /dev/null || true`
if [[ -n "$YAMLS" ]]; then
    echo "Copying streamer.yaml: $YAMLS"
    cp etc/$USE_CASE/*.yaml                                     docker/streams/etc-files/
fi

RESOURCES=`ls etc/$USE_CASE/{*.js,*.avsc,*.json,*.lst} 2> /dev/null || true`
if [[ -n "$RESOURCES" ]]; then
    echo "Copying resources: $RESOURCES"
    for file in $RESOURCES;
    do
        cp $file                                                docker/streams/home-files/
    done
fi

if [[ -f etc/$USE_CASE/custom.properties ]]; then
    cp etc/$USE_CASE/custom.properties                          docker/streams/streamer-custom/
elif [[ -f docker/streams/streamer-custom/custom.properties ]]; then
    rm docker/streams/streamer-custom/custom.properties
fi

cp etc/logback.xml                                              docker/streams/

echo "Starting container..."
(cd docker/streams && exec docker-compose up -d --build)
