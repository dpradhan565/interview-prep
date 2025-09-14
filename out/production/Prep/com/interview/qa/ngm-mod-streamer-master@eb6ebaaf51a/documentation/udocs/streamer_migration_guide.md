# Migrating Streamers

## Version 24.09 Upgrade or Rollback Method of Procedure (MOP) for Streamer

Due to the changes in the Streamer state store, rollback is only supported to specific versions after upgrading to version 24.09.

It is recommended to upgrade to the following versions before upgrading to version 24.09. If the version requirements are already met, no further upgrade is required.

*   Release 24.06 - upgrade to streamer chart version 4.3.6 or above.
*   Release 24.03 - upgrade to streamer chart version 4.2.16 or above.
*   Release 23.12 - upgrade to streamer chart version 4.1.27 or above.

## Migrating Streamer Due to Bug in Generated Schema 

This migration is applicable when upgrading to the following Streamer:

*   release 23.12 from previous releases.
*   release 23.09 (refer to MR addendum).
*   release 23.06 (refer to MR addendum).

A bug in the third-party library (SM-19951) was identified where the generated schema name for nested objects (`ConnectDefault#`):

*   may not be the same number all the time, `ConnectDefault#`.
*   is not in sequence.

A fix has been made where it ensures that the generated nested schema names are always in sequence and is the same. 

This fix will require the following manual steps in order to upgrade Streamer:

*   If the auto schema registration is disabled, a new generated schemas has to be registered first (this can be done in the ***test/pre-prod*** environment). 
*   Manually drain the repartition topic. See the [Manually Drain Repartition](#manually-drain-repartition) section.

### Manually Drain Repartition

This section is used to identify whether manual steps are required to drain the repartition.

*   Identify in the `streamer configuration` if it has `ConnectDefault#` referred to in the following places:
    *   aggregate schema
    *   output schema
    *   streamer configuration (streamer.yaml)
    *   resequencing schema

*   If there are no references for a particular Streamer in the `streamer configuration`, proceed to upgrade as normal, or else proceed to the [Manually Drain Repartition Topic](#manually-drain-repartition-topic) section.

### Manually Drain Repartition Topic

Since we are referring to the generated schema name (`ConnectDefault#`) in the `streamer configuration` and the new Streamer uses sequential name (ConnectDefault2/ConnectDefault3 etc.), it will not be able to find the old, generated names after an upgrade.

You must ensure you complete processing the existing records in the repartition topic with the following steps:

*   Create an empty temporary input topic and change the Streamer input topic to this one. This is so that Streamer does not process any new records. Deploy this.
*   Check that the Streamer consumer lag for repartition topic is "0". This means the Streamer has completed processing all of the records in the repartition topic.
*   Get the new schema that used by the Streamer for the repartition topic (this can be done in a pre-prod or test environment).
*   Update all the `streamer configuration` with the new schema names. Register the new schema if auto registration is disabled. Change the input topic back to the original topic. Deploy this.

## Migrating Streamer from 2.9.x to 2.10.x

This section provides information on migrating Streamer from version 2.9.x to 2.10.x.

### Future Deprecation of KStreams Transformer

When migrating Streamer from version 2.9.x to 2.10.0, the internal KStream API were uplift-ed from version 2.5.0 to 3.3.1 which introduce massive changes in the KStreams API. 

In hook point JS function `onCustom(_streams, _properties)`, the user is allowed to write their own custom streams logic using KStreams API. 

User must evaluate their `onCustom` logic to make sure the KStreams API usage do not break in KStreams version 3.3.1. 

For more details on the changes of KStreams API up to version 3.3, see [Upgrade Guide and API Changes](https://kafka.apache.org/33/documentation/streams/upgrade-guide).

You are advised to update the JS script if using Transformer API now for future releases. 

Although the Transformer API has not been deprecated, users are advised to change from Transformer API to Processor API as Kafka Development will deprecate the Transformer API in the future. 

For more details, see [Compatibility, Deprecation, and Migration Plan](https://cwiki.apache.org/confluence/display/KAFKA/KIP-820%3A+Extend+KStream+process+with+new+Processor+API#KIP820/:ExtendKStreamprocesswithnewProcessorAPI-Compatibility,Deprecation,andMigrationPlan).

**Note:** The Transformer API is currently still available. 

Using Processor API to replace Transformer API does the same thing, but the syntax is different.

Transformer API in Nashorn JS:

```javascript
var Transformer = Java.type('org.apache.kafka.streams.kstream.Transformer')
var KeyValue = Java.type('org.apache.kafka.streams.KeyValue')
var TransformerSupplier = Java.type('org.apache.kafka.streams.kstream.TransformerSupplier')

var myTransformer = new Transformer() {
  init: function() {
    // Implement the initialization logic here
  },

  transform: function(key, value) {
    // Implement the transformation logic here
    value.put("f3", "ccc-new")
    return new KeyValue(key, value);
  },

  close: function() {
    // Implement the cleanup logic here
  }
};

var myTransformerSupplier = new TransformerSupplier() {
  get: function() {
    return myTransformer
  }
}

function onCustom(_stream, _properties) {
  streams = _stream.branch(function(k,v) { return v.get('f1') == "B" }, function(k,v) {return true})
  streams[0]
    .transform(myTransformerSupplier)
    .to('custom-result-topic-B')
  return streams[1]
}
```

Processor API in Nashorn JS:

```javascript
var Processor = Java.type('org.apache.kafka.streams.processor.api.Processor')
var ProcessorSupplier = Java.type('org.apache.kafka.streams.processor.api.ProcessorSupplier')
var KeyValue = Java.type('org.apache.kafka.streams.KeyValue')

var myProcessorSupplier = new ProcessorSupplier() {
  get: function() {
    return new Processor() {
       context: null,

       init: function(context) {
         // Implement the initialization logic here
         this.context = context
       },

       process: function(record) {
         // Implement the processing logic here
         record.value().put("f3", "ccc-new")
         this.context.forward(record)
       },

       close: function() {
         // Implement the cleanup logic here
       }
     }
  }
}

function onCustom(_stream, _properties) {
  streams = _stream.branch(function(k,v) { return v.get('f1') == "B" }, function(k,v) {return true})
  streams[0]
    .process(myProcessorSupplier)
    .to('custom-result-topic-B')
  return streams[1]
}
```

## Accessing Headers using New Processor API

The newer processor API (org.apache.kafka.streams.processor.api.Processor) provides the capability to access headers within the functions. The following is an example of how to correctly access the headers.

```javascript
var Processor = Java.type("org.apache.kafka.streams.processor.api.Processor");
var ProcessorSupplier = Java.type("org.apache.kafka.streams.processor.api.ProcessorSupplier");
var Record = Java.type("org.apache.kafka.streams.processor.api.Record");

var myProcessorSupplier = new ProcessorSupplier() {
    get: function() {
        return new Processor() {
            context: null,

            init: function (context) {
                this.context = context;
            },
            
            process: function(record) {
				// get Headers from record instead from context
				val headers = record.headers()
				
				// get DataGarage Header from Headers
				var dgHeader = headers.lastHeader("DataGarage");

				// Implement the processing logic here
				...

				// to send record downstream, you must context.forward Record object in new Processor API as process()
				this.context.forward(new Record(record.key(), record.value(), record.timestamp(), headers))
            },

            close: function () {
            }
        };
    }
};

function onCustom(_stream, _properties) {
    return _stream.process(myProcessorSupplier);
}
```

## Migrating Streamer from 2.7.X to 2.8.X

This section provides information on migrating Streamer from version 2.7.X to 2.8.X.

### Ability to Configure Multiple Stages of the Same Type in a Streamer

Before Streamer version 2.8.0, we define all stages within a single field called `stages`, comma-separated and all configurations were defined in a field with the same stage name starting with the lower case as illustrated in the example below.

```yaml
stages: Enrichment,Custom,Aggregation
custom:
  script: /home/openet/custom.js
enrichment:
  refTableName: refOffers
  refTableTopic: streams-refOffers
  refTableKey: offerId
  enrichSchema: /home/openet/enrichment.avsc
  enrichFields: offerId:refOffers:offerName:offerName
  enrichStrategy: key
aggregation:
  script: /home/openet/sample.js
  selectKeys: f1
  countFields: f2
  firstValueFields: f3, f2:f2\_first
  lastValueFields: f4
  maxFields: f5
  minFields: f6
  sumFields: f7
  aggregateSchema: /home/openet/aggregate.avsc
  outputSchema: /home/openet/output.avsc
```

From Streamer version 2.8.0 onward, all stages must be declared in the `topology` field as a list of objects containing the `stage` and `config` fields. The `stage` field must contain the stage names as what you have in the old `stages` and the `config` that contains the same configuration as you have before.
The following configuration has the same effect as the previous example.

```yaml
topology: 
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-refOffers
      refTableKey: offerId
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refOffers:offerName:offerName
      enrichStrategy: key
  - stage: Custom
    config:
      script: /home/openet/custom.js
  - stage: Aggregation
    config:
      script: /home/openet/sample.js
      selectKeys: f1
      countFields: f2
      firstValueFields: f3, f2:f2\_first
      lastValueFields: f4
      maxFields: f5
      minFields: f6
      sumFields: f7
      aggregateSchema: /home/openet/aggregate.avsc
      outputSchema: /home/openet/output.avsc
```

**Note:** The `topology` field takes precedence over the `stage` field. This means that if `topology` is not defined, Streamer will load the configuration using the `stages` field and the stage-related field. But if `topology` is defined, the Streamer will ignore `stages` and all stage-related fields, loading only the configuration under `config`.

### No Rollback Support for Resequencing and Reprocessing Stages
 
Rollback of prior 2.8.0 versions, for example, version 2.7.X is not supported for a Streamer that has either Resequencing or Reprocessing stages.

If there is a requirement to rollback, do the following steps:

*   Stop the traffic to input topic of the Streamers.
*   Ensure all the records in the state store have been flushed.
*   Perform a Rollback.

## Migrating Streamer from 2.4.X to 2.6.X

This section provides information on migrating Streamer from version 2.4.X to 2.6.X.

### Deduplication Predicate

As Streamer version 2.6.X introduces the deduplication predicate feature, the state store is changed to accommodate this feature.

The following information remains and occurs when upgrading the Streamer:
*   There is no impact on the existing deduplication configurations that are unchanged. 
*   If existing deduplication configurations are changed to include predicate:
    *   The predicate will not take effect when the first record with a key is already in the Deduplication state store received.
    *   The predicate will only take effect from the second record onwards.
  
### Time Window Aggregation Grace Period

Before Streamer version 2.6.1, `gracePeriod` in time window aggregation only applied for `flushPredicate`. From Streamer version 2.6.1 onward, `gracePeriod` will also take effect on `timeWindow`. 

For example, if you define 10 minutes of `gracePeriod` and the current window is 10:00 am to 11:00 am. Before Streamer version 2.6.1, records will flush out from the state store at the end of the window at 11:00 am. 
In Streamer version 2.6.1, records will flush out from the state store at the end of the window including the grace period which is 11:10 am. 

## Migrating from Streamer 2.3.X to Streamer 2.4.X

Migrating Streamer from version 2.3.X to 2.4.x requires a few updates to the configurations and some behavior changes.

### Configurations Changes

*   Change the `inputTopic` to `inputTopics`. The value for `inputTopics` must be included in the YAML list syntax. 

**Example:**

   2.3.X
   ````yaml
   inputTopic: CCR-INPUT
   ````
   2.4.X
   ````yaml
   inputTopics: 
    - CCR-INPUT
   ````

### Behavior Changes

*   Change of Serde for TimeWindow and BillCycle Aggregation.
    *   The Serde state store value for TimeWindow changed from ValueAndTimestampSerde to ValueAndMetadataSerde.
    *   The Serde state store value for BillCycle changed from the default ValueSerde to ValueAndMetadataSerde. 

**Note:** You will see warnings when processing existing records in the state store after migration where data aggregation will continue as normal without any distractions. This means that the warnings displayed can be ignored.
Streamer version 2.4.x will handle the warnings and deserialize them using the old Serde if serialization failed in the background. An example of the warning message is displayed as follows:

``WARN  c.o.o.s.i.s.ValueAndMetadataSerde - Caught exception when deserialization record from state store, trying deserializing using ValueAndTimestampSerde.``
