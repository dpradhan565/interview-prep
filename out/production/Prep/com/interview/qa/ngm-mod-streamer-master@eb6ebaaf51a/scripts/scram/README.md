# Creating a Kafka cluster with SCRAM

Execute in the following order from the root folder:

```bash
./scripts/scram/generateCerts.sh
./scripts/scram/startKafka.sh
./scripts/scram/startStreams.sh
```

## Testing

### Schema Registry

```basg
curl --insecure  https://user:password@localhost:8082 --key docker/kafka-scram/ca-cert.key --cert docker/kafka-scram/ca-cert.crt:password
```

### Console Producer

Use `/etc/producer.properties` and execute the command bellow.

```properties
sasl.mechanism=SCRAM-SHA-512
security.protocol=SASL_SSL
ssl.truststore.location=/etc/kafka/secrets/kafka.consumer.truststore.jks
ssl.truststore.password=password
sasl.jaas.config=org.apache.kafka.common.security.scram.ScramLoginModule required username="kafkaclient" password="password";
ssl.key.password=password
```

```bash
export SCHEMA_REGISTRY_OPTS="-Djavax.net.ssl.trustStore=/etc/kafka/secrets/kafka.consumer.truststore.jks  -Djavax.net.ssl.trustStorePassword=password -Djavax.net.ssl.trustStoreType=jks -Djavax.net.ssl.keyStore=/etc/kafka/secrets/kafka.consumer.keystore.jks -Djavax.net.ssl.keyStoreType=jks -Djavax.net.ssl.keyStorePassword=password"
kafka-avro-console-producer \
    --bootstrap-server kafka-broker-1:19094,kafka-broker-2:29094,kafka-broker-3:39094 \
    --topic streams-input \
    --property value.schema="`cat /etc/input.avsc`" \
    --property schema.registry.url=https://user:password@kafka-schema-registry:8082 \
    --property basic.auth.credentials.source=URL \
    --producer.config /etc/producer.properties
```

```bash
export SCHEMA_REGISTRY_OPTS="-Djavax.net.ssl.trustStore=/etc/kafka/secrets/kafka.consumer.truststore.jks  -Djavax.net.ssl.trustStorePassword=password -Djavax.net.ssl.trustStoreType=jks -Djavax.net.ssl.keyStore=/etc/kafka/secrets/kafka.consumer.keystore.jks -Djavax.net.ssl.keyStoreType=jks -Djavax.net.ssl.keyStorePassword=password"
kafka-avro-console-consumer \
    --bootstrap-server kafka-broker-1:19094,kafka-broker-2:29094,kafka-broker-3:39094 \
    --topic streams-output \
    --property schema.registry.url=https://user:password@kafka-schema-registry:8082 \
    --property basic.auth.credentials.source=URL \
    --consumer.config /etc/producer.properties \
    --from-beginning
```

| For debugging add `-Djavax.net.debug=all` to `SCHEMA_REGISTRY_OPTS`