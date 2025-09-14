# Streamer Error Handling

This section describes how Streamer handle each type of errors at the parent level and at different stages.

## Parent Level

This section illustrates the categorization of records that goes into the global error topic.

**Note:** `srteamerConfig/errorCategory` is an optional field. If you need to categorize the records to go into the global error topic, the `srteamerConfig/errorCategory` field is then required.

The following fields are added into the header as a part of the categorization.

```
{
    "_processedStageID": "app_id",
    "_categories": [ET4000,VT2000],
    "_categories_count": 1,0,-1 (default:1)
}
```

The `_processedStageID` and `_categories_count` headers are added when Streamer fails to read (for example, deserialization exception) and is removed if the record is successfully read by Streamer.

``` yaml
streamer.yaml: |
  bootstrapServers: odf-cluster-kafka-bootstrap:9092
  schemaRegistryUrl: http://odf-cluster-schema-registry:8081
  appId: ngmstreamersessionenrich
  inputTopics: [streams-input]
  outputTopic: streams-output
  numStreamThreads: 1
  defaultValueSerde: org.apache.kafka.common.serialization.Serdes$DoubleSerde
  errorTopic: streams-global-error
  errorCategory: ET04
  stages: Enrichment
  enrichment:
    refTableName: refOffers
    refTableTopic: streams-input-enrich
    refTableKey: offerId
    enrichSchema: /home/openet/streamer-resources/enrichment.avsc
    enrichFields: offerId:refOffers:offerName:offerName
    enrichStrategy: key
    errorTopic: streams-error
```
**Note:** The deserialization exception is created by changing the `defaultValueSerde` value where the record will be sent to the global error topic.

**topic:streams-global-error**
To query `streams-global-error` content, execute the following command.

``` bash
$ kubectl exec -it kafkacat-76f54ddbf7-twf8j -- kcat -b odf-cluster-kafka-bootstrap:9092 -r http://odf-cluster-schema-registry:8081 -C -s value=avro -o beginning -f 'Headers: %h\nKey: %k\nValue: %s\n' -Z -t streams-error

Headers: _origin=input.csv,_origin-type=sftpfilestreamsource,_categories=ET04,_processedStageID=ngmstreamersessionenrich,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "eventTime": {"long": 1582838760000}, "_line": {"string": "2037,1037,false,Active,1582838760000"}, "_error": null}
Headers: _origin-type=sftpfilestreamsource,_origin=input.csv,_processedStageID=ngmstreamersessionenrich,_processing-count_ngmstreamerreprocess=,_stages=appId:ngmstreamerreprocess|Reprocess:2,_categories=ET04,_categories_count=0
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "eventTime": {"long": 1582838760000}, "_line": {"string": "2037,1037,false,Active,1582838760000"}, "_error": null}
Headers: _origin=input.csv,_origin-type=sftpfilestreamsource,_processing-count_ngmstreamerreprocess=,_stages=appId:ngmstreamerreprocess|Reprocess:2|Reprocess:0,_categories=ET04,_categories_count=-1
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "offerName": {"string": "Data20GB"}, "eventTime": {"long": 1582838760000}}

```

Upon successfully read, the `_categories_count` and `_processedStageID` headers will be removed.

**topic:streams-output**
To query `streams-output` content, execute the following command.

``` bash
$ kubectl exec -it kafkacat-76f54ddbf7-twf8j -- kcat -b odf-cluster-kafka-bootstrap:9092 -r http://odf-cluster-schema-registry:8081 -C -s value=avro -o beginning -f 'Headers: %h\nKey: %k\nValue: %s\n' -Z -t streams-output

Headers: _origin=input.csv,_origin-type=sftpfilestreamsource,_processing-count_ngmstreamerreprocess=,_stages=appId:ngmstreamerreprocess|Reprocess:2|Reprocess:0
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "offerName": {"string": "Data20GB"}, "eventTime": {"long": 1582838760000}}
```

## Stage Aggregation

The following errors are captured by Streamer and sends the record to the error topic if configured, or else the record is discarded. The Streamer will continue to process the next record normally. 

1. Record with parsing failure and validation failure marked by Source Connector. 
2. The configured Avro field path does not exist in the record. This includes the following configurations:
   - config/selectKeys
   - config/countFields
   - config/firstValueFields
   - config/lastValueFields
   - config/maxFields
   - config/minFields
   - config/sumFields
   - config/cycleEndDay
   - config/cycleStartDay
   - config/cycleTimeZone
3. The configured Avro field path in the record consist invalid type of value. This includes the following configurations:
   - config/selectKeys
   - config/countFields
   - config/firstValueFields
   - config/lastValueFields
   - config/maxFields
   - config/minFields
   - config/sumFields
   - config/cycleEndDay
   - config/cycleStartDay
   - config/cycleTimeZone
4. Any exceptions thrown from the hookpoint script function, `defineKeyMapper`.
5. Any exceptions thrown from the hookpoint script function, `defineAggregator`.

Exceptionally, the following errors will halt Streamer processing.

1. Missing Avro field path of record for `config/sequenceNumber` configuration.
2. Invalid type of record value for `config/sequenceNumber` configuration.
3. Any unexpected exception thrown which does not define the lists above.

The `_error` field in the topic is used to log the error records. This field is only applicable for the Aggregation stage.

If only one record is received and the record contains error, the record will not be aggregated and it is only sent to the error topic.  

If more than one record is received and some of the records contain error, the records will be aggregated and sent to the output topic with the `_error` field set to the error records. 
Those error records is sent to the error topic as well.

```
[2024-08-19 08:11:10,717] INFO [Consumer clientId=console-consumer, groupId=console-consumer-774] Found no committed offset for partition streams-output-9-0 (org.apache.kafka.clients.consumer.internals.ConsumerCoordinator)
CreateTime:1724054860602        {2024-08-19T08:06:00,{A}}       {"f2":{"string":"A1"},"v1":{"int":4},"_error":{"array":["A,Z,1,2,1580515260000","A,Z,1,2,1580515260000"]},"_metric":{"map":{"processing-time-millis":"96.00","processing-latency-max":"60","processing-total":"6","parse-error":"2.00","processing-latency-avg":"16.0","processing-rate":"0.00"}}}
```

## Stage Route

Streamer captures the following errors and sends the record to the error topic. Streamer will then continue to process the next record in the usual way.
1. Predicate evaluation fails.
2. Hookpoint script function `onRoute` execution fails.
