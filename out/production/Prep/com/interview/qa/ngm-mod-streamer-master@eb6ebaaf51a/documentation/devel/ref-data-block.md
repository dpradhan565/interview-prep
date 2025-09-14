# NET-19521 issue

## How to Reproduce
1. Start Kafka Environment
    ```bash
    ./scripts/startKafka.sh
    ./scripts/createTopics.sh
    ```
2. Start Streamer
    ```bash
    ./scripts/send-input.sh enrichment
    ```
3. Inject Data
    ```bash
    ./scripts/send-input.sh enrichment
    ```
4. Wait for streamer process everything (few seconds) and stop Streamer
    ```bash
    docker stop streams
    ```
5. Set streams-input-enrich retention.ms=1000
    ```bash
    docker exec -it kafka bash
    kafka-configs --zookeeper zookeeper:2181  --entity-type topics --alter --add-config retention.ms=1000 --entity-name streams-input-enrich
    ```
6. Wait until Kafka cleanups it (look kafka logs or query the topic)
    ```bash
    ./scripts/consume-records.sh streams-input-enrich
    ```
7. Set streams-input-enrich back to default retention.ms=604800000 
    ```bash
    docker exec -it kafka bash
    kafka-configs --zookeeper zookeeper:2181  --entity-type topics --alter --add-config retention.ms=604800000 --entity-name streams-input-enrich
    ```
8. Restart Streamer
    ```bash
    docker start streams
    ```

## Possible Solutions

1. Reduce poll timeout and skip waiting after a time without records
```java
try (KafkaConsumer<String, GenericRecord> consumer = new KafkaConsumer<>(refConsumerConfig)) {
        consumer.assign(currentAssignedPartitions);
        consumer.seekToBeginning(currentAssignedPartitions);

        boolean blocked = true;

        while (run.get()) {
            // This poll can be smaller than max.poll.internval
            // Please read it https://kafka.apache.org/documentation/#consumerconfigs_max.poll.interval.ms
            // Using a bigger value here can increase processing latency
            ConsumerRecords<String, GenericRecord> poll = consumer.poll(Duration.ofSeconds(1)); // max block 1s

            if (blocked && poll.isEmpty()) {
                highWatermarks.forEach((key, value) -> {
                    latch.countDown();
                });
                blocked = false;
            } else {
                for (ConsumerRecord<String, GenericRecord> cr : poll) {
                    TopicPartition topicPartition = new TopicPartition(cr.topic(), cr.partition());

                    try {
                        topicToStorageMap.get(cr.topic())
                                .process(cr.key(), cr.value());
                    } catch (Exception e) {
                        statistics.incrementErrorCounter();
                        log.error("Failed to process consumer record {}", cr, e);
                    } finally {
                        statistics.increment(topicPartition);
                    }
                    if (blocked) {
                        Long highWatermark = highWatermarks.get(topicPartition);
                        log.info("Checking high watermark for topic partition {} with offset {} and high watermark {}", topicPartition, cr.offset(), highWatermark);
                        if (highWatermark != null && cr.offset() >= (highWatermark - 1)) {
                            latch.countDown();
                            highWatermarks.remove(topicPartition);
                            log.info("Finished preload for topic partition {}", topicPartition);
                        }
                        blocked = highWatermarks.size() > 0;
                    }
                }
            }
        }
    }
}
```
2. Check current position before polling and compare with highWatermarks. Use method https://kafka.apache.org/33/javadoc/org/apache/kafka/clients/consumer/KafkaConsumer.html#position(org.apache.kafka.common.TopicPartition)