# Streamer Service

Amdocs Network Data Fabric Streamer is a suite of streaming applications built using Kafka Streams API running on the SBA Core platform. The applications perform stateful transformations on real-time records.
Currently, deduplication and aggregation (rolling and windowed) are supported. We shall enhance the streamer with enrichment, filtering, correlation, etc., in future releases.

The applications consume topics and write to topics. Records are serialized to the Avro payload and the structure is governed by Avro schema in Confluent the schema registry. 
Pluggable modules are supported. You can define the modules to be executed in the stream topology. Each module represents one or more stream processors in the topology.
In each module, there are hook points where you can perform additional tasks and/or augment the logic using JavaScript.

## Supported Transformations or Stages

The following transformations or stages are supported:
* Aggregation
* Correlation
* Custom
* Deduplication
* Enrichment
* File Sequence Check
* Mapping
* Re-Processing
* Re-Sequencing 
* Route
* Split
* Validation

## Headers

The following are the headers used internally by Streamer:

* **purge**—To purge the bill cycle or windowed aggregation record in the state store. 
* **_stages**—To record streamer appId, processing stage, and processing latency.

## User Topics

Input topic and output topic are user topics. They are not created automatically by the stream applications. You need to create them prior to starting the application.

When the sessionTimeout or timeWindow or Re-Sequencing is configured, a repartition topic needs to be created with the name of "`<storeName>-repartition`".

Repartition topic is one of the internal topics that are usually auto-created. A new processor is implemented in lieu of reusing the built-ins and therefore, manual creation of the repartition topic is required.

**Attention:** When Re-Sequencing is configured, both the output topic and repartition topic must be created with a single partition only.

## Sample Schema

The following shows a sample schema in AVSC format, which is used in aggregation schema and output schema. 

**/home/openet/input.avsc**
``` json
{
  "type":"record",
  "namespace":"odf\_default",
  "name":"input",
  "fields": [
    {
      "name":"f1",
      "type":"string"
    },
    {
      "name":"f2",
      "type":"string"
    },
    {
      "name":"v1",
      "type":"int"
    },
    {
      "name":"v2",
      "type":"int"
    },
    {
      "name":"r1",
      "type":"int"
    },
    {
      "name":"s1",
      "type":"int"
    },
    {
      "name":"t1",
      "type":"long"
    }
  ]
}
```

## Logging

Streamer ships with the default logging configuration which logs to **/var/log/odf/odf-streamer.log** in JSON format.

This is picked up by the ODF Observability Filebeat configuration. 

The following shows an example of the **logback.xml** file content.

**logback.xml**

``` xml
<configuration debug="false" scan="true" scanPeriod="5 seconds">
    <jmxConfigurator />

    <appender name="Console" class="ch.qos.logback.core.ConsoleAppender">
        <!-- encoders are by default assigned the type ch.qos.logback.classic.encoder.PatternLayoutEncoder -->
        <encoder>
            <pattern>
                %d{ISO8601} \[%thread\] %-5level %logger{36} - %marker{} - %msg%n
            </pattern>
        </encoder>
    </appender>

    <appender name="AsyncConsole" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>1000</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <appender-ref ref="Console" />
    </appender>

    <property name="LOG\_DIR" value="/var/log/odf" />
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">

        <file>${LOG\_DIR}/odf-streamer.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <!-- daily rollover -->
            <fileNamePattern>${LOG\_DIR}/odf-streamer.%d{yyyy-MM-dd}-%i.log</fileNamePattern>
            <maxFileSize>10MB</maxFileSize>
            <!-- keep 30 days' worth of history -->
            <maxHistory>30</maxHistory>
        </rollingPolicy>

        <encoder class="ch.qos.logback.core.encoder.LayoutWrappingEncoder">
            <layout class="ch.qos.logback.contrib.json.classic.JsonLayout">
                <timestampFormat>yyyy-MM-dd'T'HH:mm:ss</timestampFormat>
                <timestampFormatTimezoneId>Etc/UTC</timestampFormatTimezoneId>
                <jsonFormatter class="ch.qos.logback.contrib.jackson.JacksonJsonFormatter"></jsonFormatter>
                <appendLineSeparator>true</appendLineSeparator>
            </layout>
        </encoder>

    </appender>

    <appender name="AsyncFile" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>1000</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <appender-ref ref="FILE" />
    </appender>

    <root level="info">
        <appender-ref ref="Console" />
        <appender-ref ref="AsyncFile" />
    </root>

</configuration>
```

## Custom Properties

Streamer supports custom service parameters or properties that can be used in the user-defined hook point scripts. The properties defined in the **custom.properties** file can be passed as an argument to the hook point scripts.

Properties defined in the **custom.properties** file can be updated without the need for the Streamer to be restarted.

The following shows an example of the **custom.properties** file content.

**custom.properties**

``` properties
user=ANDF_USER
status=ACTIVE
key=abc
```

## Complex type field configurations

Complex schema type is support in various field-based configurations, such as
- deduplication: config/lookupKeys
- aggregation: config/selectKeys
- aggregation: config/countFields
- aggregation: config/firstValueFields
- aggregation: config/lastValueFields
- aggregation: config/maxFields
- aggregation: config/minFields
- aggregation: config/sumFields
- aggregation: config/concatFields
- aggregation: config/cycleEndDay
- aggregation: config/cycleStartDay
- aggregation: config/cycleTimeZone
- resequencing: config/sortKeys
- resequencing: config/selectKeys
- enrichment: config/enrichFields
- enrichment: config/optionalEnrichFields
- validation: config/rules/fields

Example configure multiple level field path (RECORD or MAP) is using coma-separated field path, `vehicle.car.brand`. 

While ARRAY type fields use numbering index to configure field path `students.0`.

Supported complex schema type included
- nested RECORD field,
- ARRAY of string field,
- ARRAY of RECORD field,
- MAP of string field.

Over complex structures is not supported currently such as
- ARRAY of MAP field,
- MAP of RECORD field,
- MAP of ARRAY field.

All predicate fields do not support coma-separated field path.

## State Store Interactive Query

To enable the state store interactive query, configure the `serverPort` in the Streamer configuration and Streamer will start a Rest service that listens at the port number during startup.

You could also set the `serviceName` parameter to change the endpoint prefix. The default values is `streamer-interactive-query`.

The default full URL address is `http[s]://<streamer-pod-ip>:<serverPort>/<serviceName>/v1/<endpoint path>`.

This endpoint supports both the HTTP/1.1 and HTTP/2 protocols. When TLS is enabled (using `global.tls_enabled` or `cert_manager.enabled` flag), the endpoint will be served over HTTPS.

```yaml
appId: streamer
bootstrapServers: kafka:29092
schemaRegistryUrl: https://schema-registry:8082
inputTopics:
    - streams-input
outputTopic: streams-output
stages: Resequencing,Aggregation
aggregation:
    script: /home/openet/sample.js
    selectKeys: f1
    lastValueFields: f1,f2
    sumFields: v1,v2
    maxFields: s1:s1_max
    minFields: s1:s1_min
    aggregateSchema: /home/openet/aggregate.avsc
    outputSchema: /home/openet/output.avsc
    storeName: streams-aggregate-store
    timeWindow: 5m
    flushInactivity: 1m
resequencing:
    sortKeys: f1,s1
    sortOrder: desc,asc
    flushInactivity: 1m
    storeName: streams-resequencing-store
eventTime: t1
serverPort: 9001
serviceName: streamer-interactive-query
```

The user can interact by calling the REST endpoint from Streamer. Currently, only one REST URL endpoint is supported in Streamer. 

### /stateStore/\<storeName\>/count Path 

To retrieve the record count for a specific state store when it has not been flushed. 

There are three REST query parameters supported, and the user must use at least one or more.

[]: # (FILEPATH: /home/dhariks/masterbranch/amdocs/ngm-mod-streamer/documentation/udocs/streamer.md)

## Query Parameters

| Query parameter | Description |
|-----------------|-------------|
| keyPrefix       | Matches any record key prefix and increments the record count.  |
| keyExact        | Matches any record key that exactly matches the full value and increments the record count. |
| keyRegex        | Matches any record key that matches the specified regex and increments the record count.(not supported in v2). |


**Note:** For v2 of the API, only the `keyPrefix` and `keyExact` parameters are supported, and one of them must be provided as a query parameter. 
When the key in statestore is a windowed key, then both parameters should follow the format `<startTime,endTime,key(,zoneid:zoneId)>`, where `startTime` and `endTime` are in epoch format, and `key` can be either partial or complete. 
The `zoneid` is optional and should be specified if the state store is associated with the bill cycle aggregation streamer. If the bill cycle aggregation streamer has `config/cycleTimeZone` configured, the relevant value must be specified. 
The default value is UTC, represented by the `zoneid` `Z`. For more details on `cycleTimeZone`, see Bill Cycle Aggregation in the [Streamer Configuration](streamer_config.md#bill-cycle-aggregation) topic. 

Note the following differences:

* **keyExact** - Must include `startTime`, `endTime`, `key`, and optionally `zoneid`. These parameter matches records that exactly match the specified full value.
* **keyPrefix** - Can be a prefix of the complete key. However, each part of the key (that is, `startTime`, `endTime`, or `key`) must be fully specified.

**Curl Command Example (v1)**

```bash
curl localhost:9001/streamer-interactive-query/v1/stateStore/streams-aggregate-store/count?keyPrefix=%7b2020-02-27T21:25:00
curl localhost:9001/streamer-interactive-query/v1/stateStore/streams-aggregate-store/count?keyExact=%7b2020-02-27T21:30:00,%7bF%7d%7d
curl localhost:9001/streamer-interactive-query/v1/stateStore/streams-aggregate-store/count?keyRegex=.*
```

**Note:** You should not include the `{ }` characters for the curl command. For example, "{" should be replaced with "%7b". This is so that the URL is parse-able by the Jetty server that runs underneath. 

**Curl Command Example (v2)**

```bash
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyPrefix=1728255600000
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyPrefix=1728255600000,1730937600000
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyPrefix=1728255600000,1730937600000,5000000007
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyPrefix=1728255600000,1730937600000,5000000007,59117271562170100357
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyPrefix=1728255600000,1730937600000,5000000007,59117271562170100357,zoneid:Europe/Dublin
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyExact=1728255600000,1730937600000,5000000001,59117271562170100357,zoneid:Europe/Dublin
curl localhost:9001/streamer-interactive-query/v2/stateStore/billcycle-aggregate-store/count?keyExact=1728255600000,1730937600000,5000000001,59117271562170100357,zoneid:Z
```

When executing the GET query, Streamer will first look up its local state store followed by the remote state stores of all other instances given the Streamer pod replicas is more than one. The count of all state stores will consolidate and return to the REST response.

**Note:** The performance of the `keyPrefix` API is dependent on the number of records in the state store for the given key. Retrieving the record count using `keyPrefix` can be slower if the state store contains a large number of records for the specified key.

**Example Response**

`{"172.17.0.18":0,"172.17.0.17":0}` where it returns the record count in the state store for each Streamer instances. 

## References

**Streams Architecture:** [https://kafka.apache.org/24/documentation/streams/core-concepts](https://kafka.apache.org/24/documentation/streams/core-concepts)

**Streams DSL:** [https://docs.confluent.io/current/streams/developer-guide/dsl-api.html](https://docs.confluent.io/current/streams/developer-guide/dsl-api.html)

**Nashorn Javascript:** [https://docs.oracle.com/javase/10/nashorn/introduction.htm#JSNUG136](https://docs.oracle.com/javase/10/nashorn/introduction.htm#JSNUG136)
