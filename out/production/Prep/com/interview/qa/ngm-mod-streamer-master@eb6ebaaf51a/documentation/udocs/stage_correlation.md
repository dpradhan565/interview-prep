# Correlation Stage

A Correlation Stage allows you to match two records from different Streams based on their key. 
This stage implements seven types of correlation and allows custom implementations.

Following are the correlation types:
* ALL_RECORDS
* ONLY_MATCH 
* NO_MATCH
* ALL_IN_LEFT
* ALL_IN_RIGHT
* ONLY_IN_LEFT
* ONLY_IN_RIGHT

## Only Match Example

**streamer.yaml**
```yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
  - stage: Correlation
    storeName: correlation-state-store
    timeWindow: 2h
    correlationType: ONLY_MATCH
    config:
      left:
        source: other-topic
        selectKeys: f1, f2
        errorTopic: other-topic-error
      right:
        selectKeys: g1, g2
        errorTopic: streams-input-error
```

## Kafka Stream Native Example

**streamer.yaml**
```yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
  - stage: Correlation
    config:
      script: /home/openet/native-correlation.js
      left:
        source: other-topic
```

**native-correlation.js**

```javascript
var SchemaBuilder = Java.type("org.apache.avro.SchemaBuilder")
var JoinWindows = Java.type("org.apache.kafka.streams.kstream.JoinWindows")
var Duration = Java.type("java.time.Duration");
var GenericData = Java.type("org.apache.avro.generic.GenericData");
var StreamJoined = Java.type("org.apache.kafka.streams.kstream.StreamJoined");
var Serdes = Java.type("org.apache.kafka.common.serialization.Serdes");

/**
 * This function build a new Generic AVRO recording with left and right values. 
 * Both values can be null, but not at the same time.
 **/
function valueJoiner(leftValue, rightValue) {
    var schema = (leftValue != null ? leftValue : rightValue).getSchema();
    var outputSchema = SchemaBuilder.record("Pair")
                                    .namespace("com.amdocs.andf")
                                    .fields()
                                        .name("left").type().optional().type(schema)
                                        .name("right").type().optional().type(schema)
                                    .endRecord();
    var newValue = new GenericData.Record(outputSchema);
    newValue.put("left", leftValue);
    newValue.put("right", rightValue);
    return newValue;
}

function defineCorrelation(_leftStream, _rightStream, _defaultValueSerde, _properties) {
    return _leftStream.leftJoin(_rightStream,
                                valueJoiner,
                                JoinWindows.of(Duration.ofMinutes(10)),
                                StreamJoined.with(Serdes.String(), _defaultValueSerde, _defaultValueSerde)
                                            .withName("merged-window"));
}
```

## Configuring Forwarding to a Stage or a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:
* sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or
* sending the records to a specific stage downstream and skipping the stages in between.

`successDestination` is the topic or stage that the records will be forwarded after the logic for this stage is completed.
`errorDestination` is the topic or the stage to forward the error records.

The syntax for forwarding to a stage is `$s_` followed by the `alias` of the stage to which the records will be forwarded.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Note:** `successDestination` is located under `config`. There are two `errorDestination` for correlation—located under ***config/left*** and ***config/right***.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Correlation
    config:
      correlationType: ONLY_IN_LEFT
      timeWindow: 1m
      storeName: streams-correlation-store
      left:
        source: left-topic
        selectKeys: subscriberId
        errorTopic: error-topic
        errorDestination: error-destination-topic
      successDestination: $s_correlation.2
    alias: correlation.1
  - stage: Route
    config:
      descriptors:
        - predicate: left.country=="ireland"
          destination: streams-route
      defaultDestination: streams-route-default
      errorTopic: streams-route-error
      mode: ROUTE
    alias: route.1
  - stage: Correlation
    config:
      correlationType: ONLY_IN_LEFT
      timeWindow: 1m
      storeName: streams-correlation-store-2
      left:
        source: left-topic
        selectKeys: subscriberId
      successDestination: streams-correlation
    alias: correlation.2
```

In this example,
* the records that are successfully processed by `correlation.1` stage will be sent directly to `correlation.2` stage, `route.1` will be skipped.
* the records that are successfully processed by `correlation.2` stage will be sent directly to `streams-correlation` topic.
* the error records will be sent directly to `error-destination-topic` and will skip all the downstream stages.
* `errorDestination` takes precedence over `errorTopic`. In the case where both are configured, `errorTopic` is ignored.

```yaml
topology:
  - stage: Correlation
    config:
      storeName: correlation-state-store
      complementTopic: streams-complement-output
      correlationType: ONLY_MATCH
      timeWindow: 2m
      successDestination: $s_route.2
      left:
        source: left-topic
        selectKeys: firstName, lastName, $h_position
        errorDestination: $s_route.3
      right:
        selectKeys: firstName, lastName, $h_position
        errorDestination: $s_route.3
    alias: correlation.1
  - stage: Route
    config:
      descriptors:
        - predicate: fields.imsi=="1"
          destination: streams-route-1-0
      defaultDestination: streams-default-route-1-0
      errorTopic: streams-error-1
      mode: ROUTE
    alias: route.1
  - stage: Route
    config:
      descriptors:
        - predicate: source=="RIGHT"
          destination: streams-route-2-0
      defaultDestination: streams-default-route-2-0
      errorTopic: streams-error-2
      mode: ROUTE
    alias: route.2
  - stage: Route
    config:
      descriptors:
        - predicate: fields.imsi=="1"
          destination: streams-route-3-0
      defaultDestination: streams-default-route-3-0
      errorDestination: streams-error-3
      mode: ROUTE
    alias: route.3
```

In this example,
* the records that are successfully processed by `correlation.1` stage, if it is able to find `firstName` and `lastName` and header `position` in the input-topic and left-topic records and the values matches, the records will be sent directly to `route.2` stage where `route.1` will be skipped.
* if there is an error selecting the `firstName` and `lastName` and the header `position` keys are either on the left or right, left-topic or input-topic, the records will be sent directly to `route.3` stage, `route.1` where `route.2` will be skipped.

## Configuring "addTopicNameHeader"

The `addTopicNameHeader` configuration property were introduced to support the sending of records along with the topic name in the header.

**Sample Streamer Configuration**
 
```yaml
replicaCount: 1
fullnameOverride: ngm-streamer-correlation-stage-test
image:
  pullPolicy: Always
streamerConfig:   
  bootstrapServers: odf-cluster-kafka-bootstrap:9092
  schemaRegistryUrl: http://odf-cluster-schema-registry:8081
  appId: ngm-streamer-correlation-stage-test
  addTopicNameHeader: true
  inputTopics: [stream-1, stream-2]
  outputTopic: output-correlation-hookpoint
  topology:
    - stage: Correlation
      config:
        script: /home/openet/hookpoints/hookpoint.js
        storeName: correlation-state-store
        complementTopic: streams-complement-output
        correlationType: ALL_RECORDS
        timeWindow: 1m
        left:
          source: left-topic
          selectKeys: firstName, lastName
          errorTopic: left-error
        right:
          selectKeys: firstName, lastName
          errorTopic: right-error
  cacheMaxBytesBuffering: 0
  commitIntervalMs: 30000
  numStreamThreads: 6
  compressionType: snappy
```

**Note:**  The `addTopicNameHeader` configuration property allows records to be sent with the topic name in the header. This is useful to track the origin of records.

The `addTopicNameHeader` is set to 'true' in the provided Streamer configuration. This means that the topic name will be added to the header for all of the records.

For the correlation example given in the configuration, the header value will be set as `left-topic` only when the correlation condition is met, and the record passes from the source side. 
The input topic name will be used in the header in all other conditions.
