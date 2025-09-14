# Re-sequencing Stage

Performs re-sequencing on the input stream by key or value.

Re-sequencing supports multi-level sorting by key or value. Both the top-level and nested fields (of the Avro record) will support sorting by value. All records are stored in the key-value store and sorted at the time of emittance. 
Emittance is triggered at an interval, a specific date/time, or based on inactivity.

The null first comparator is implemented in the built-in comparator or sequencer.

Re-sequencing supports these data types—Strings and numeric types such as int, long, float, and double. 
For other data types, `Objects.toString` is called and its output is used for comparison.

Technically, re-sequencing can be placed anywhere in the pipeline. For example, before the aggregation or after the de-duplication.

Only one re-sequencing instance must be used in the end-to-end streaming pipeline. Having more than one instance will result in segregated processing of records for multiple partitions, and therefore, the in-sequence order will not be guaranteed at downstream.

It is recommended to run two or multiple instances of an Aggregation-only streamer and one instance of a Re-Sequencing-only streamer.

To re-sequence a huge amount of data at a time having memory constraints. To prevent hitting memory issues, see [Resource Allocation Guide](https://bitbucket.openet.com/projects/ODF/repos/ngm-solution/browse/documentation/udocs/deployment_guide/resources_allocation_guideline.md).

**Example**

``` yaml
topology:
  - stage: Resequencing
    config:
      sortKeys: f1
      sortOrder: asc
      preserveKey: true
      flushInactivity: 30m
      flushInterval: 12h
      flushTime: 05:00
      storeName: streams-resequencing-store
```

## Configuring Forwarding to a Stage or a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:

* sending the records directly to a topic after the logic for this stage has been completed, skipping all the downstream stages, or
* sending the records to a specific stage downstream and skipping the stages in between.

`successDestination` is the topic or stage to which the records will be forwarded after the logic for this stage is completed. 
`errorDestination` is the topic or stage to which the error records will be forwarded.

The syntax for forwarding to a stage is `$s_` followed by the alias of the stage that the records will be forwarded to.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up an `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

successDestination example:
```yaml
topology:
  - stage: Resequencing
    config:
      sortKeys: subscriberId
      sortOrder: desc
      preserveKey: true
      flushInactivity: 10s
      storeName: streams-resequencing-store
      successDestination: $s_resequence.2
    alias: resequence.1
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      selectKeys: country
      storeName: streams-aggregate-store-2
      errorTopic: streams-error
      timeWindow: 1m
    alias: aggregation.1
  - stage: Resequencing
    config:
      sortKeys: subscriberId
      sortOrder: asc
      preserveKey: true
      flushInactivity: 10s
      storeName: streams-resequencing-store1
      successDestination: streams-resequencing-topic
    alias: resequence.2
```

In this example,
* the records that are successfully processed by `resequence.1` stage will be sent directly to `resequence.2` stage, `aggregation.1` will be skipped.
* the records that are successfully processed by `resequence.2` stage will be sent directly to the streams-resequencing-topic topic.

**errorDestination Example:**

```yaml
topology:
  - stage: Resequencing
    config:
      sortKeys: subscriberId_k
      sortOrder: desc
      preserveKey: true
      flushInactivity: 10s
      storeName: streams-resequencing-store
      errorDestination: $s_resequence.2
    alias: resequence.1
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      selectKeys: country
      storeName: streams-aggregate-store-2
      errorTopic: streams-error
      timeWindow: 1m
    alias: aggregation.1
  - stage: Resequencing
    config:
      sortKeys: subscriberId_k
      sortOrder: asc
      preserveKey: true
      flushInactivity: 10s
      storeName: streams-resequencing-store1
      errorDestination: streams-resequence-error
    alias: resequence.2
```

In this example,
* the error records from `resequence.1` stage will be sent directly to `resequence.2` stage, `aggregation.1` will be skipped.
* the error records from `resequence.2` stage will be sent directly to the streams-mapping-error-2 topic.
* `errorDestination` takes precedence over `errorTopic`. If both are configured, `errorTopic` is ignored.

**Headers support:**

Headers are now supported in the `sortKeys` and `selectKeys` configuration parameters as well as for the `defineComparator` hookpoint.
In the case of hookpoint, headers will be available only if the `enableHeaders` configuration parameter is set to "true".

**Configuration example:**

``` yaml
topology:
  - stage: Resequencing
    config:
      sortKeys: $h_h1, $h_h2
      selectKeys: $h_h1, $h_h2
      sortOrder: asc
      preserveKey: true
      flushInactivity: 30m
      flushInterval: 12h
      flushTime: 05:00
      storeName: streams-resequencing-store
      script: /home/openet/resequencing.js
      enableHeaders: true
```

Content of `resequencing.js`:

```
function defineComparator(_left, _right, _properties) {
    var h1LeftBytes = _left.headers().iterator().next().value();
    var h1RightBytes = _right.headers().iterator().next().value();
    var h1LeftString = new java.lang.String(h1LeftBytes, java.nio.charset.StandardCharsets.UTF_8);
    var h1RightString = new java.lang.String(h1RightBytes, java.nio.charset.StandardCharsets.UTF_8);
    return h1LeftString.compareTo(h1RightString);
}
```

## Automatic Cleanup of Repartition Topics

This feature introduces the ability to automatically clean up repartition topics used by the Streamer.
By enabling the `repartitionTopicAutoCleanup` property, resource management is enhanced, and unnecessary retention of intermediate data is prevented.

**Key Property**

`repartitionTopicAutoCleanup: true`

When this property is set to 'true', the repartition topic used will follow the name pattern:

```php
<appId>-<storeName>-repartition
```

**Configuration Example**

```yaml
  bootstrapServers: odf-cluster-kafka-bootstrap:9092
  schemaRegistryUrl: http://odf-cluster-schema-registry:8081
  appId: ngm-streamer-app
  inputTopics: ['streams-input']
  outputTopic: streams-output
  eventTime: t1
  stages: Resequencing
  resequencing:
    script: /home/openet/streamer-resources/hookpoint.js
    preserveKey: true
    flushInactivity: 1m
    storeName: streams-resequencing-store
    enableHeaders: true
    repartitionTopicAutoCleanup: true
```

In this example, the repartition topic, `ngm-streamer-app-streams-resequencing-store-repartition` is in use. 
This topic needs to be created pre-streamer initiation.

## Efficient Resequencing Strategies for Large Datasets

Resequencing a large amount of data is a challenge. The dataset can be split by increasing the number of threads, but in some cases, global sequencing is required. 
It is impossible to resequence a large amount of data in a short period of time, and Kafka requires that all tasks to have a limited execution time. 

To allow resequencing of all data without causing rebalancing or other timeout exceptions, the resequencing operation is performed in time-limited steps. 
Each minute, a task of at most 1 minute is executed, which involves loading, sorting, and flushing the data.

The `maxPunctuateDurationMs` property controls the maximum time a punctuator should take. 
The default value is set to 56 seconds (56000). This means that in the worst-case scenario, the punctuator will use 90% of the time checking which records need to be flushed and 10% of the time polling and processing the input records. 
Using a higher value will impact the application lag. Therefore, it is important to monitor the input and state store repartition topic lag.

```yaml
bootstrapServers: kafka:9092
schemaRegistryUrl: http://schema-registry:8081
inputTopics:
    - streams-input
outputTopic: streams-output
processingGuarantee: exactly_once_v2
topology:
  - stage: Resequencing
    config:
      sortKeys: token, subscriber_id
      storeName: resequencing-store
      maxPunctuateDurationMs: 45000 ## Flush will use at most 45 seconds in each step, leaving 15 seconds for polling and processing operations.
      cronSchedules:
        - 0 1/15 * * * *
cacheMaxBytesBuffering: 0
numStreamThreads: 1
compressionType: snappy
```

**Note:** When the flush operation requires more than one task to complete, the following warning will be logged indicating that this was necessary to avoid transaction issues. This is not an issue.

`Stop resequencing operation to avoid timeouts!`

### Memory Usage

In the previous versions, an issue was identified that blocked loading all data during resequencing. When more than 1 million records needs to be loaded, the flush operation takes too much time, preventing data polling. 
This issue was identified by an increasing state store lag. After limiting the maximum punctuate duration (`maxPunctuateDurationMs`), Streamer is able to load all data into the state store. 
However, this also means that more memory is used during the load and flush operations.

If all records need to be flushed together, more resources are required. Performance tests identified that flush 2 million records in a single thread required 2 CPUs, 35 GB of memory, and 12 GB of local ephemeral storage.

To reduce or limit the memory usage, the `flushLimit` can be used. When limiting the flush size, all records are read, but only the values that will be flushed are kept in memory. 
The number of loaded values are reduced, resulting in less memory usage. However, using `flushLimit` will not reduce the need for ephemeral storage.

```yaml
bootstrapServers: kafka:9092
schemaRegistryUrl: http://schema-registry:8081
inputTopics:
    - streams-input
outputTopic: streams-output
processingGuarantee: exactly_once_v2
topology:
  - stage: Resequencing
    config:
      sortKeys: token, subscriber_id
      storeName: resequencing-store
      maxPunctuateDurationMs: 45000 ## Flush will use at most 45 seconds in each step, leaving 15 seconds for polling and processing operations.
      flushLimit: 100000            ## It will limit the loaded records in memory in 100000
      cronSchedules:
        - 0 1/15 * * * *
cacheMaxBytesBuffering: 0
numStreamThreads: 1
compressionType: snappy
```
