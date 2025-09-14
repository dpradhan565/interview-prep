# Lineage

Lineage is kept as part of the Kafka record headers.

## _stages
Configuration to enable or disable adding of lineage in the record header is `enableMetadata` which accepts a Boolean value. By default, the value is true.

The `_stages` header will be added in the following stages:
- Aggregation - TimeWindow
- Aggregation - Session
- Aggregation - BillCycle
- Correlation
- Custom
- Deduplication
- Enrichment
- Mapping
- Reprocess
- Resequencing
- Route
- Validation

The stages that are not included are as follows:
- Aggregation - Rolling
- FileSequenceCheck

`_stages` use the `_stages:appId:<streamer-name>|<stage-name>:<latency>|<stage-name>:<latency>` format where latency is in nanoseconds. Multiple stages are supported in the `_stages` header and it is separated by the pipeline, "|". The configured `alias` name will be used instead of the `stage` name when defined.

The example below shows the `_stages` and `_reprocessing_count` in the record headers.

```
bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --from-beginning --topic <topic name> --property print.timestamp=true --property print.headers=true
CreateTime:1657682078573        _stages:appId:ngm-streamer-enrich|Enrichment:12133,_processing-count:1   <record value>
```

**Important:**
  * All the headers information from the input record (if exists) will persist after going through each stage to the output topic or if the record is sent to the error topic.
  * If a record goes through the Aggregation stage, all the prior headers will be removed and a new `_stages header` will be added. If the record errors display and sent to the error topic, the headers will be persisted.
  * For the custom stage, if the custom script removes the headers added for lineage, latency will default to "0". 
  * For the custom stage, if in the `_streams.branch` or redirect to a different topic, `(_streams.to)` used in the resulting output will not have lineage supported. Lineage is only supported on the returned Stream by the script. 
