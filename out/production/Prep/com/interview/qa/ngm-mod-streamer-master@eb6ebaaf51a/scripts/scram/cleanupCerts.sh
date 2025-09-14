#! /bin/bash

find docker/kafka-scram -name '*.csr' -exec rm -- '{}' +
find docker/kafka-scram -name '*.crt' -exec rm -- '{}' +
find docker/kafka-scram -name '*.pem' -exec rm -- '{}' +
find docker/kafka-scram -name '*.key' -exec rm -- '{}' +
find docker/kafka-scram -name '*.req' -exec rm -- '{}' +
find docker/kafka-scram -name '*.srl' -exec rm -- '{}' +
find docker/kafka-scram -name '*.jks' -exec rm -- '{}' +
find docker/kafka-scram -name '*_creds' -exec rm -- '{}' +
find docker/kafka-scram/*/conf -name '*.conf' -exec rm -- '{}' +