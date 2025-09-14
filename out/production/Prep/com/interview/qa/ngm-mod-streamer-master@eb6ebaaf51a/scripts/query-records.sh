///usr/bin/env jbang "$0" "$@" ; exit $?
//REPOS openet-modules-release-repository=https://artifactory.openet.com/artifactory/modules-release
//DEPS org.apache.kafka:kafka-clients:3.0.0
//DEPS io.confluent:kafka-avro-serializer:5.5.0
//DEPS info.picocli:picocli:4.6.2
//DEPS org.slf4j:slf4j-nop:1.7.9

import static java.util.Arrays.asList;
import static java.util.Objects.nonNull;

import java.time.Duration;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.StreamSupport;
import java.util.stream.Collectors;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.CountDownLatch;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;

import org.apache.avro.generic.GenericRecord;
import org.apache.avro.generic.GenericArray;
import org.apache.avro.Schema;

import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig;

@Command(name = "query-records", mixinStandardHelpOptions = true, version = "kafka-query-message 1.0", description = "Query messages into Kafka Topic")
class KafkaConsumeRecordsComand implements Callable<Integer> {

    @Option(names = { "--bootstrap-server" }, required = true, description = "REQUIRED: The server(s) to connect to.")
    private String bootstrapServer;

    @Option(names = { "--schema-registry" }, description = "REQUIRED: The schema registry server to connect to.")
    private String schemaRegistry;

    @Option(names = { "--topic" }, required = true, description = "The topic id to consume on.")
    private String topic;

    public static void main(String... args) {
        int exitCode = new CommandLine(new KafkaConsumeRecordsComand()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Properties configProperties = new Properties();
            configProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
            configProperties.put(ConsumerConfig.GROUP_ID_CONFIG, "groupId-" + UUID.randomUUID().toString());
            configProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
            configProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class);
            if (nonNull(schemaRegistry)) {
                configProperties.put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, schemaRegistry);
            }
            configProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");


            Runtime.getRuntime().addShutdownHook(new Thread("streams-shutdown-hook") {
                                                    @Override
                                                    public void run() {
                                                        running.set(false);
                                                        try {
                                                            latch.await();
                                                        } catch (InterruptedException ie) {
                                                            Thread.currentThread().interrupt();
                                                        }
                                                    }
                                                });

            long lastMessage = System.nanoTime();
            List<ConsumerRecord<String, GenericRecord>> records = new ArrayList<>();
            try (KafkaConsumer<String, GenericRecord> consumer = new KafkaConsumer<>(configProperties)) {
                consumer.subscribe(asList(topic));
                while (running.get()) {
                    consumer.poll(Duration.ofSeconds(1)).forEach(this::print);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        latch.countDown();
        return 0;
    }

    private void print(ConsumerRecord<String, GenericRecord> record) {
        System.out.println(String.format("Timestamp: %d \t Partition: %d \t Offset: %d \t Key: %s \t Headers: %s \t Value: %s", 
                                         record.timestamp(),
                                         record.partition(), 
                                         record.offset(), 
                                         record.key(),
                                         serializeHeaders(record.headers()),
                                         record.value()));
    }

    private Map<String, String> serializeHeaders(Headers headers) {
        Map<String, String> bucket = new HashMap<>();
        for (Header header: headers) {
            bucket.put(header.key(), new String(header.value()));
        }
        return bucket;
    }
    
    private AtomicBoolean running = new AtomicBoolean(true);
}