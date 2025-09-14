#!/bin/bash -e
USE_CASE=$1

if [[ -z "$USE_CASE" ]]; then
    USE_CASE="default"
fi

echo "Using use case: $USE_CASE"

mkdir -p docker/streams-scram/package
mkdir -p docker/streams-scram/etc-files
mkdir -p docker/streams-scram/home-files
mkdir -p docker/streams-scram/secrets
mkdir -p docker/streams-scram/streamer-custom
mkdir -p docker/streams-scram/create-topic-files

echo "Removing old stream files..."
rm -f docker/streams-scram/{package/*,etc-files/*,home-files/*,secrets/*,streamer-custom/*,create-topic-files/*}

echo "Copying streamer jars...."
cp package/target/streamer-package-*.tar.gz                     docker/streams-scram/package/

YAMLS=`ls etc/$USE_CASE/*.yaml 2> /dev/null || true`
if [[ -n "$YAMLS" ]]; then
    echo "Copying streamer.yaml: $YAMLS"
    cp etc/$USE_CASE/*.yaml                                     docker/streams-scram/etc-files/
fi

RESOURCES=`ls etc/$USE_CASE/{*.js,*.avsc,*.json,*.lst,*.txt} 2> /dev/null || true`
if [[ -n "$RESOURCES" ]]; then
    echo "Copying resources: $RESOURCES"
    for file in $RESOURCES;
    do
        cp $file                                                docker/streams-scram/home-files/
    done
fi

if [[ -f etc/$USE_CASE/custom.properties ]]; then
    cp etc/$USE_CASE/custom.properties                          docker/streams-scram/streamer-custom/
elif [[ -f docker/streams-scram/streamer-custom/custom.properties ]]; then
    rm docker/streams-scram/streamer-custom/custom.properties
fi

cp docker/kafka-scram/consumer/*                                            docker/streams-scram/secrets/
cp docker/kafka-scram/zookeeper_client_jaas.conf                            docker/streams-scram/create-topic-files/

cp etc/logback.xml                                              docker/streams-scram/

echo "Starting container..."
(cd docker/streams-scram && exec docker-compose up -d --build)
