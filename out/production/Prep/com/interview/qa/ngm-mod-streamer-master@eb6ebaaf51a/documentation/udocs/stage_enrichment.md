# Enrichment Stage

Enrichment is a stage that performs enrichment on the incoming records with values from the reference data. The reference data loaded through a topic is kept in the memory.

The field value is used as a lookup key to identify the reference data in the reference table, followed by extracting a (sub)field value from the reference data and uses this value to enrich the record field.

Enrichment can be performed to the record the value or to the record header. To perform a record header enrichment, the target field name must be prefixed with `header.` (deprecated) or `$h_`. When this is done, a Kafka record header is added with the target field name as the key and the reference data value as the value.
This allows you to add metadata from a reference data source as the Kafka record headers. 

The input record header can be used as a lookup key for the reference table that is `$h_customHeader:ref-a-table:f1:f1`:

*  match a record from the reference table, `ref-a-table` using the value extracted from the input record's header, `customHeader` matching the reference table key configuration.
*  inject the `f1` field from the reference record into the `f1` field of the output record.

This header is based on the lookup and the header enrichment is applicable for `enrichFields` and `optionalEnrichFields` configuration.

A topic is used as the source to produce multiple sets of reference data.
For example, RefTopic is the input for ref table A that is "keyed" by field A, and is also the input for ref table B, which is "keyed" by field B.
The Streamer uses ref table A and ref table B to enrich the records.

Lookup can be defined in steps. For example, to enrich field A in the record,
* first, lookup ref table A and extract a (sub)field value, 
* then, use field A to lookup ref table B, and, etc.

If the lookup has failed in any steps, the unaltered original record is written to the error topic. To retry, the operator will have to consume the records from this topic and re-produce them to the input topic.

The reference data is deleted when you provide a null value in the message.

## Resource Guideline

In Enrichment, Java variables are used to load the entire reference data. You need to make sure the resources given to the Streamer is sufficient to load the reference data especially when setting up a huge reference data.

You must consider the following two configuration: 
1. Pod resource limit
2. SBA service resource limit

### Pod Resource Limit

You can increase the memory limit or provide an infinite memory limit according to the use case requirements and hardware specifications.

**Example**

```yaml
odf-streamer:  
  replicaCount: 1
  nodeSelector:
    node-role.kubernetes.io/worker: "true"
  resources:
      # remove limits will give infinite memory limit
      # limits:
      #   cpu: 4
      #   memory: 2G
    requests:
      cpu: 1
      memory: 9500Mi
```

### SBA Service Resource Limit

Streamer service is wrapped with SBA service. The JVM limit is configured in the SBA base container. To increase the SBA service resource limit, you must modify `/opt/deploy/SBA/config/java-options/memory-options` within the Streamer pod. 

The default memory option in Streamer service is as follows:

```bash
bash-5.1$ cat /opt/deploy/SBA/config/java-options/memory-options
-XX:+PrintFlagsFinal
-XX:MaxRAMPercentage=50.0
```

You can create your own `configmap` and mount it into the Streamer pod to overwrite the memory options.

**Example when the maximum heap size is set to 400G**

```yaml
apiVersion: v1
kind: ConfigMap
data:
  memory-options: |
    -XX:+PrintFlagsFinal
    -XX:MaxHeapSize=400G
metadata:
  name: test-java-options-configmap
  namespace: misc
```

## Examples

### Reference Data Offers 

**topic: streams-ref-offers**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-offers --property value.schema="`cat etc/offer.avsc`"
{"offerId":1001,"offerName":"Data10GB","entitlement":10000,"renewalDate":"02-05-2020","eventTime":1582838760000}
{"offerId":1002,"offerName":"Data20GB","entitlement":20000,"renewalDate":"30-05-2020","eventTime":1582838760000}
{"offerId":1001,"offerName":"Data10GB","entitlement":10000,"renewalDate":"02-06-2020","eventTime":1582838760000}
{"offerId":1002,"offerName":"Data20GB","entitlement":20000,"renewalDate":"30-06-2020","eventTime":1582838760000}
{"offerId":1001,"offerName":"Data10GB","entitlement":10000,"renewalDate":"02-07-2020","eventTime":1582838760000}
```

**table: refOffers**

| Key/offerId | Value                                                                                                            |
|------------ | ---------------------------------------------------------------------------------------------------------------- |
| 1001        | {"offerId":1001,"offerName":"Data10GB","entitlement":10000,"renewalDate":"02-07-2020","eventTime":1582838760000} |
| 1002        | {"offerId":1002,"offerName":"Data20GB","entitlement":20000,"renewalDate":"30-06-2020","eventTime":1582838760000} |


### Reference Data Subscribers

**topic: streams-ref-subscribers**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-subscribers --property value.schema="`cat etc/subscriber.avsc`"
{"subscriberId":2001,"postcode":35500,"contract":"NULL","eventTime":1582838760000}
{"subscriberId":2002,"postcode":39500,"contract":"12months","eventTime":1582838760000}
{"subscriberId":2003,"postcode":62500,"contract":"24months","eventTime":1582838760000}
{"subscriberId":2004,"postcode":89500,"contract":"12months","eventTime":1582838760000}
{"subscriberId":2005,"postcode":77500,"contract":"NULL","eventTime":1582838760000}
```

**table: refSubscribers**

| Key/offerId | Value                                                                                  |
| ----------- | -------------------------------------------------------------------------------------- |
| 2001        | {"subscriberId":2001,"postcode":35500,"contract":"NULL","eventTime":1582838760000}     |
| 2002        | {"subscriberId":2002,"postcode":39500,"contract":"12months","eventTime":1582838760000} |
| 2003        | {"subscriberId":2003,"postcode":62500,"contract":"24months","eventTime":1582838760000} |
| 2004        | {"subscriberId":2004,"postcode":89500,"contract":"12months","eventTime":1582838760000} |
| 2005        | {"subscriberId":2005,"postcode":77500,"contract":"NULL","eventTime":1582838760000}     |

### Reference Data OffersRange

**topic: streams-ref-offers-range**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-offers-range --property value.schema="`cat etc/offers_range.avsc`"
{"offerId_start":1001,"offerId_end":1010,"offerName":"Data10GB","entitlement":10000,"renewalDate":"02-05-2020","eventTime":"2020-09-16 01:00:00+00:00"}
{"offerId_start":1011,"offerId_end":1020,"offerName":"Data20GB","entitlement":20000,"renewalDate":"30-05-2020","eventTime":"2020-09-17 01:00:00+00:00"}
{"offerId_start":1021,"offerId_end":1030,"offerName":"Data30GB","entitlement":30000,"renewalDate":"31-07-2020","eventTime":"2020-09-18 01:00:00+00:00"}
{"offerId_start":1031,"offerId_end":1040,"offerName":"Data40GB","entitlement":40000,"renewalDate":"20-01-2020","eventTime":"2020-09-14 01:00:00+00:00"}
{"offerId_start":1041,"offerId_end":1050,"offerName":"Data50GB","entitlement":50000,"renewalDate":"21-04-2020","eventTime":"2020-09-14 01:00:00+00:00"}
{"offerId_start":1051,"offerId_end":1060,"offerName":"Data60GB","entitlement":60000,"renewalDate":"30-08-2020","eventTime":"2020-09-15 01:00:00+00:00"}
{"offerId_start":1061,"offerId_end":1070,"offerName":"Data70GB","entitlement":70000,"renewalDate":"22-05-2020","eventTime":"2020-09-16 10:00:00+00:00"}
```

**table:refOffersRange**

| Key/offerId     | Value                                                                                                                                                   |
|---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1001:1010       | {"offerId_start":1001,"offerId_end":1010,"offerName":"Data10GB","entitlement":10000,"renewalDate":"02-05-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 1011:1020       | {"offerId_start":1011,"offerId_end":1020,"offerName":"Data20GB","entitlement":20000,"renewalDate":"30-05-2020","eventTime":"2020-09-17 01:00:00+00:00"} |
| 1021:1030       | {"offerId_start":1021,"offerId_end":1030,"offerName":"Data30GB","entitlement":30000,"renewalDate":"31-07-2020","eventTime":"2020-09-18 01:00:00+00:00"} |
| 1031:1040       | {"offerId_start":1031,"offerId_end":1040,"offerName":"Data40GB","entitlement":40000,"renewalDate":"20-01-2020","eventTime":"2020-09-14 01:00:00+00:00"} |
| 1041:1050       | {"offerId_start":1041,"offerId_end":1050,"offerName":"Data50GB","entitlement":50000,"renewalDate":"21-04-2020","eventTime":"2020-09-14 01:00:00+00:00"} |
| 1051:1060       | {"offerId_start":1051,"offerId_end":1060,"offerName":"Data60GB","entitlement":60000,"renewalDate":"30-08-2020","eventTime":"2020-09-15 01:00:00+00:00"} |
| 1061:1070       | {"offerId_start":1061,"offerId_end":1070,"offerName":"Data70GB","entitlement":70000,"renewalDate":"22-05-2020","eventTime":"2020-09-16 10:00:00+00:00"} |

**topic:streams-ref-subscribers-market**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-subscribers-market --property value.schema="`cat etc/subscriberMarket.avsc`"
{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","renewalDate":"02-05-2020","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","renewalDate":"30-05-2020","eventTime":"2020-09-17 01:00:00+00:00"}
{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3","renewalDate":"31-07-2020","eventTime":"2020-09-18 01:00:00+00:00"}
{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","renewalDate":"20-01-2020","eventTime":"2020-09-14 01:00:00+00:00"}
{"subscriberId":1005,"offerId":1055,"offerName":"MKTS5","renewalDate":"21-04-2020","eventTime":"2020-09-14 01:00:00+00:00"}
{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","renewalDate":"30-08-2020","eventTime":"2020-09-15 01:00:00+00:00"}
{"subscriberId":1007,"offerId":1074,"offerName":"MKTS7","renewalDate":"22-05-2020","eventTime":"2020-09-16 10:00:00+00:00"}
```

**table:refSubscribersMarket**

| Key/offerId | Value                                                                                                                       |
| ----------- | --------------------------------------------------------------------------------------------------------------------------- |
| 1001        | {"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","renewalDate":"02-05-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 1012        | {"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","renewalDate":"30-05-2020","eventTime":"2020-09-17 01:00:00+00:00"} |
| 1023        | {"subscriberId":1003,"offerId":1023,"offerName":"MKTS3","renewalDate":"31-07-2020","eventTime":"2020-09-18 01:00:00+00:00"} |
| 1034        | {"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","renewalDate":"20-01-2020","eventTime":"2020-09-14 01:00:00+00:00"} |
| 1055        | {"subscriberId":1005,"offerId":1055,"offerName":"MKTS5","renewalDate":"21-04-2020","eventTime":"2020-09-14 01:00:00+00:00"} |
| 1061        | {"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","renewalDate":"30-08-2020","eventTime":"2020-09-15 01:00:00+00:00"} |
| 1074        | {"subscriberId":1007,"offerId":1074,"offerName":"MKTS7","renewalDate":"22-05-2020","eventTime":"2020-09-16 10:00:00+00:00"} |

**topic:streams-ref-npa-nxx**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-npa-nxx --property value.schema="`cat etc/refNpaNxx.avsc`"
{"npanxx_start":1001,"npanxx_end":1010,"offerName":"MKTN1","eventTime":"2020-09-16 01:00:00+00:00"}
{"npanxx_start":1011,"npanxx_end":1020,"offerName":"MKTN2","eventTime":"2020-09-17 01:00:00+00:00"}
{"npanxx_start":1021,"npanxx_end":1030,"offerName":"MKTN3","eventTime":"2020-09-18 01:00:00+00:00"}
{"npanxx_start":1031,"npanxx_end":1040,"offerName":"MKTN4","eventTime":"2020-09-15 01:00:00+00:00"}
{"npanxx_start":1041,"npanxx_end":1050,"offerName":"MKTN5","eventTime":"2020-09-16 10:00:00+00:00"}
```

**table:refNpaNxx**

| Key/offerId      | Value                                                                                               |
| ---------------- | --------------------------------------------------------------------------------------------------- |
| 1001:1011        | {"npanxx_start":1001,"npanxx_end":1010,"offerName":"MKTN1","eventTime":"2020-09-16 01:00:00+00:00"} |
| 1011:1011        | {"npanxx_start":1011,"npanxx_end":1020,"offerName":"MKTN2","eventTime":"2020-09-17 01:00:00+00:00"} |
| 1021:1021        | {"npanxx_start":1021,"npanxx_end":1030,"offerName":"MKTN3","eventTime":"2020-09-18 01:00:00+00:00"} |
| 1031:1031        | {"npanxx_start":1031,"npanxx_end":1040,"offerName":"MKTN4","eventTime":"2020-09-15 01:00:00+00:00"} |
| 1041:1041        | {"npanxx_start":1041,"npanxx_end":1050,"offerName":"MKTN5","eventTime":"2020-09-16 10:00:00+00:00"} |

**topic:streams-ref-offers-key-range**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-offers --property value.schema="`cat etc/offerKeyRange.avsc`"

{"offerId":1,"offerStart":101101,"offerEnd":101133,"offerName":"Data133GB","entitlement":10000,"renewalDate":"11-01-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":1,"offerStart":101134,"offerEnd":101166,"offerName":"Data166GB","entitlement":10000,"renewalDate":"12-01-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":1,"offerStart":101167,"offerEnd":101200,"offerName":"Data200GB","entitlement":10000,"renewalDate":"13-01-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":2,"offerStart":101201,"offerEnd":101250,"offerName":"Data250GB","entitlement":10000,"renewalDate":"21-02-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":2,"offerStart":101251,"offerEnd":101300,"offerName":"Data300GB","entitlement":10000,"renewalDate":"22-02-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":3,"offerStart":101301,"offerEnd":101325,"offerName":"Data325GB","entitlement":10000,"renewalDate":"30-03-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":3,"offerStart":101326,"offerEnd":101375,"offerName":"Data375GB","entitlement":10000,"renewalDate":"31-03-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":3,"offerStart":101376,"offerEnd":101400,"offerName":"Data400GB","entitlement":10000,"renewalDate":"29-03-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":4,"offerStart":101401,"offerEnd":101450,"offerName":"Data450GB","entitlement":10000,"renewalDate":"04-04-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":4,"offerStart":101451,"offerEnd":101500,"offerName":"Data500GB","entitlement":10000,"renewalDate":"14-04-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":5,"offerStart":101501,"offerEnd":101550,"offerName":"Data550GB","entitlement":10000,"renewalDate":"14-04-2020","eventTime":"2020-09-16 01:00:00+00:00"}
,{"offerId":5,"offerStart":101551,"offerEnd":101600,"offerName":"Data600GB","entitlement":10000,"renewalDate":"14-04-2020","eventTime":"2020-09-16 01:00:00+00:00"}
```

**table:refOffersKeyRange**

| offerId:\[offerStart:offerEnd] | Value                                                                                                                                                              |
| ------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1:\[101101:101133]             | {"offerId":1,"offerStart":101101,"offerEnd":101133,"offerName":"Data133GB","entitlement":10000,"renewalDate":"11-01-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 1:\[101134:101166]             | {"offerId":1,"offerStart":101134,"offerEnd":101166,"offerName":"Data166GB","entitlement":10000,"renewalDate":"12-01-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 1:\[101167:101200]             | {"offerId":1,"offerStart":101167,"offerEnd":101200,"offerName":"Data200GB","entitlement":10000,"renewalDate":"13-01-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 2:\[101201:101250]             | {"offerId":2,"offerStart":101201,"offerEnd":101250,"offerName":"Data250GB","entitlement":10000,"renewalDate":"21-02-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 2:\[101251:101300]             | {"offerId":2,"offerStart":101251,"offerEnd":101300,"offerName":"Data300GB","entitlement":10000,"renewalDate":"22-02-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 3:\[101301:101325]             | {"offerId":3,"offerStart":101301,"offerEnd":101325,"offerName":"Data325GB","entitlement":10000,"renewalDate":"30-03-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 3:\[101326:101375]             | {"offerId":3,"offerStart":101326,"offerEnd":101375,"offerName":"Data375GB","entitlement":10000,"renewalDate":"31-03-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 3:\[101376:101400]             | {"offerId":3,"offerStart":101376,"offerEnd":101400,"offerName":"Data400GB","entitlement":10000,"renewalDate":"29-03-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 4:\[101401:101450]             | {"offerId":4,"offerStart":101401,"offerEnd":101450,"offerName":"Data450GB","entitlement":10000,"renewalDate":"04-04-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 4:\[101451:101500]             | {"offerId":4,"offerStart":101451,"offerEnd":101500,"offerName":"Data500GB","entitlement":10000,"renewalDate":"14-04-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 5:\[101501:101550]             | {"offerId":5,"offerStart":101501,"offerEnd":101550,"offerName":"Data550GB","entitlement":10000,"renewalDate":"14-04-2020","eventTime":"2020-09-16 01:00:00+00:00"} |
| 5:\[101551:101600]             | {"offerId":5,"offerStart":101551,"offerEnd":101600,"offerName":"Data600GB","entitlement":10000,"renewalDate":"14-04-2020","eventTime":"2020-09-16 01:00:00+00:00"} |

### Enrichment 1

**topic: streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      enrichFields: offerId:refOffers:offerName:offerName
      errorTopic: streams-error
```

**topic: streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000, "offerName": "Data10GB"}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000, "offerName": "Data20GB"}
```

### Enrichment 2
**topic: streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      enrichFields: offerId:refOffers:offerName:offerName,offerId:refOffers:renewalDate:renewalDate
      errorTopic: streams-error
```

**topic: streams-output**
``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000, "offerName": "Data10GB", "renewalDate":"02-07-2020"}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000, "offerName": "Data20GB", "renewalDate":"30-06-2020"}
```

### Enrichment 3

**topic: streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers,refSubscribers
      refTableTopic: streams-ref-offers,streams-ref-subscribers
      refTableKey: offerId,subscriberId
      enrichSchema: schemas/enrich.avsc
      enrichFields: offerId:refOffers:offerName:offerName,subscriberId:refSubscribers:postcode:postcode
      errorTopic: streams-error
```

**topic: streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000, "offerName": "Data10GB", "postcode": 35500}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000, "offerName": "Data20GB", "postcode": 39500}
```

### Enrichment 4

Translate an enum string to its literal value.

**Example**: From "enum1Text":"ENUM_HUNDRED_ONE" to "enum1Text":101.

**topic: streams-ref1**

``` bash
$ sudo kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref1 --property value.schema="`cat enum_reference_all.avsc`"
{"enum1Text":"ENUM_HUNDRED_ONE","enum2Text":"null","enumLiteralValue":101}
{"enum1Text":"ENUM_HUNDRED_TWO","enum2Text":"null","enumLiteralValue":102}
{"enum1Text":"ENUM_HUNDRED_THREE","enum2Text":"null","enumLiteralValue":103}
{"enum1Text":"ENUM_HUNDRED_FOUR","enum2Text":"null","enumLiteralValue":104}
{"enum1Text":"ENUM_HUNDRED_FIVE","enum2Text":"null","enumLiteralValue":105}
{"enum1Text":"ENUM_HUNDRED_SIX","enum2Text":"null","enumLiteralValue":106}
{"enum1Text":"ENUM_HUNDRED_SEVEN","enum2Text":"null","enumLiteralValue":107}
{"enum1Text":"ENUM_HUNDRED_EIGHT","enum2Text":"null","enumLiteralValue":108}
{"enum1Text":"ENUM_HUNDRED_NINE","enum2Text":"null","enumLiteralValue":109}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_ONE","enumLiteralValue":201}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_TWO","enumLiteralValue":202}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_THREE","enumLiteralValue":203}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_FOUR","enumLiteralValue":204}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_FIVE","enumLiteralValue":205}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_SIX","enumLiteralValue":206}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_SEVEN","enumLiteralValue":207}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_EIGHT","enumLiteralValue":208}
{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_NINE","enumLiteralValue":209}
```

**sample streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: ref1,ref2
      refTableTopic: streams-ref1,streams-ref1
      refTableKey: enum1Text,enum2Text
      optionalEnrichFields: /home/openet/fields.lst
      enrichSchema: /home/openet/enriched_schema_ref_new.avsc
```

**sample fields.lst**

``` fields
f4[*].f4_2[*].f4_2_2[*].enum1Text:ref1:enumLiteralValue
f4[*].f4_2[*].f4_2_2[*].enum2Text:ref2:enumLiteralValue
```

**Note:** It is not recommended to add the destination field on the enum enrichment. The enum enrichment will only take the actual field to be enriched. The following enrich field example will not work.

`f4[*].f4_2[*].f4_2_2[*].enum1Text:ref1:enumLiteralValue:enum1IntValue`

**topic: streams-input**
``` bash
$ sudo kafka-json-schema-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-input --property print.key=true
null    {"f1":"value1","f2":12345,"f3":true,"f4":[{"f4_1":"value4_1_1","f4_2":[{"f4_2_1":"value4_2_1A","f4_2_2":[{"enum1Text":"ENUM_HUNDRED_ONE","enum2Text":"ENUM_TWOHUNDRED_ONE"},{"enum1Text":"ENUM_HUNDRED_TWO","enum2Text":"ENUM_TWOHUNDRED_TWO"},{"enum1Text":"ENUM_HUNDRED_FOUR"}]}],"f4_3":4301},{"f4_1":"value4_1_2","f4_2":[{"f4_2_1":"value4_2_1B","f4_2_2":[{"enum1Text":"ENUM_HUNDRED_SEVEN","enum2Text":"ENUM_TWOHUNDRED_THREE"},{"enum1Text":"ENUM_HUNDRED_NINE","enum2Text":"ENUM_TWOHUNDRED_FIVE"},{"enum2Text":"ENUM_TWOHUNDRED_EIGHT"}]},{"f4_2_1":"value4_2_1C","f4_2_2":[{"enum1Text":"ENUM_HUNDRED_EIGHT"},{"enum1Text":"ENUM_HUNDRED_NINE","enum2Text":"ENUM_TWOHUNDRED_SIX"},{"enum2Text":"ENUM_TWOHUNDRED_FIVE"}]}],"f4_3":4302}],"f5":1623513600000}
```

**topic: streams-output**

``` bash
$ sudo kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true
null    {"f1":{"string":"value1"},"f2":{"double":12345.0},"f3":{"boolean":true},"f4":{"array":[{"io.confluent.connect.avro.ConnectDefault6":{"f4_3":{"long":4301},"f4_2":{"array":[{"io.confluent.connect.avro.ConnectDefault10":{"f4_2_2":{"array":[{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":101},"enum2Text":{"int":201}}},{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":102},"enum2Text":{"int":202}}},{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":104},"enum2Text":null}}]},"f4_2_1":{"string":"value4_2_1A"}}}]},"f4_1":{"string":"value4_1_1"}}},{"io.confluent.connect.avro.ConnectDefault6":{"f4_3":{"long":4302},"f4_2":{"array":[{"io.confluent.connect.avro.ConnectDefault10":{"f4_2_2":{"array":[{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":107},"enum2Text":{"int":203}}},{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":109},"enum2Text":{"int":205}}},{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":null,"enum2Text":{"int":208}}}]},"f4_2_1":{"string":"value4_2_1B"}}},{"io.confluent.connect.avro.ConnectDefault10":{"f4_2_2":{"array":[{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":108},"enum2Text":null}},{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":{"int":109},"enum2Text":{"int":206}}},{"io.confluent.connect.avro.ConnectDefault13":{"enum1Text":null,"enum2Text":{"int":205}}}]},"f4_2_1":{"string":"value4_2_1C"}}}]},"f4_1":{"string":"value4_1_2"}}}]},"f5":{"long":1623513600000}}
```

**sample enriched schema**

``` JSON
{
	"type": "record",
	"name": "enrichment_enum_literal_value",
	"fields": [
		{
			"name": "f1",
			"type": [
				"null",
				"string"
			],
			"default": null
		},
		{
			"name": "f2",
			"type": [
				"null",
				"double"
			],
			"default": null
		},
		{
			"name": "f3",
			"type": [
				"null",
				"boolean"
			],
			"default": null
		},
		{
			"name": "f4",
			"type": [
				"null",
				{
					"type": "array",
					"items": [
						"null",
						{
							"type": "record",
							"name": "ConnectDefault6",
							"namespace": "io.confluent.connect.avro",
							"fields": [
								{
									"name": "f4_3",
									"type": [
										"null",
										"long"
									],
									"default": null
								},
								{
									"name": "f4_2",
									"type": [
										"null",
										{
											"type": "array",
											"items": [
												"null",
												{
													"type": "record",
													"name": "ConnectDefault10",
													"fields": [
														{
															"name": "f4_2_2",
															"type": [
																"null",
																{
																	"type": "array",
																	"items": [
																		"null",
																		{
																			"type": "record",
																			"name": "ConnectDefault13",
																			"fields": [
																				{
																					"name": "enum1Text",
																					"type": [
																						"null",
																						"string",
                                                                                        "int"
																					],
																					"default": null
																				},
																				{
																					"name": "enum2Text",
																					"type": [
																						"null",
																						"string",
                                                                                        "int"
																					],
																					"default": null
																				}
																			]
																		}
																	]
																}
															],
															"default": null
														},
														{
															"name": "f4_2_1",
															"type": [
																"null",
																"string"
															],
															"default": null
														}
													]
												}
											]
										}
									],
									"default": null
								},
								{
									"name": "f4_1",
									"type": [
										"null",
										"string"
									],
									"default": null
								}
							]
						}
					]
				}
			],
			"default": null
		},
		{
			"name": "f5",
			"type": [
				"null",
				"long"
			],
			"default": null
		}
	],
	"connect.name": "enrichment_enum_literal_value"
}
```

**Note:** The example above uses 2 enum fields to be translated to its literal value. In the event you want to translate more enum fields from the input topic, a few things need to be performed to achieve that. 

The example below illustrates how to perform the required changes from translating 2 enum fields as shown above to translating them to 4 enum fields.

1. Prepare an updated reference topic schema.

``` 
		{
		  "type":"record",
		  "namespace":"odf_default",
		  "name":"enum_reference",
		  "fields":[
			{
			  "name":"enum1Text",
			  "type":"string"
			},
			{
			  "name":"enum2Text",
			  "type":"string"
			},
			,
			{
			  "name":"enum3Text",
			  "type":"string"
			},
			,
			{
			  "name":"enum4Text",
			  "type":"string"
			},
			{
			  "name":"enumLiteralValue",
			  "type":"int"
			}
		  ]
		}
```

2. Prepare an updated reference topic data.

```
		[{"enum1Text":"ENUM_HUNDRED_ONE","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":101},
		{"enum1Text":"ENUM_HUNDRED_TWO","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":102},
		{"enum1Text":"ENUM_HUNDRED_THREE","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":103},
		{"enum1Text":"ENUM_HUNDRED_FOUR","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":104},
		{"enum1Text":"ENUM_HUNDRED_FIVE","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":105},
		{"enum1Text":"ENUM_HUNDRED_SIX","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":106},
		{"enum1Text":"ENUM_HUNDRED_SEVEN","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":107},
		{"enum1Text":"ENUM_HUNDRED_EIGHT","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":108},
		{"enum1Text":"ENUM_HUNDRED_NINE","enum2Text":"null","enum3Text":"null","enum4Text":"null","enumLiteralValue":109},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_ONE","enum3Text":"null","enum4Text":"null","enumLiteralValue":201},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_TWO","enum3Text":"null","enum4Text":"null","enumLiteralValue":202},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_THREE","enum3Text":"null","enum4Text":"null","enumLiteralValue":203},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_FOUR","enum3Text":"null","enum4Text":"null","enumLiteralValue":204},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_FIVE","enum3Text":"null","enum4Text":"null","enumLiteralValue":205},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_SIX","enum3Text":"null","enum4Text":"null","enumLiteralValue":206},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_SEVEN","enum3Text":"null","enum4Text":"null","enumLiteralValue":207},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_EIGHT","enum3Text":"null","enum4Text":"null","enumLiteralValue":208},
		{"enum1Text":"null","enum2Text":"ENUM_TWOHUNDRED_NINE","enum3Text":"null","enum4Text":"null","enumLiteralValue":209},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_ONE","enum4Text":"null","enumLiteralValue":301},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_TWO","enum4Text":"null","enumLiteralValue":302},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_THREE","enum4Text":"null","enumLiteralValue":303},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_FOUR","enum4Text":"null","enumLiteralValue":304},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_FIVE","enum4Text":"null","enumLiteralValue":305},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_SIX","enum4Text":"null","enumLiteralValue":306},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_SEVEN","enum4Text":"null","enumLiteralValue":307},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_EIGHT","enum4Text":"null","enumLiteralValue":308},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"ENUM_THREEHUNDRED_NINE","enum4Text":"null","enumLiteralValue":309},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_ONE","enumLiteralValue":401},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_TWO","enumLiteralValue":402},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_FOUR","enumLiteralValue":403},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_FOUR","enumLiteralValue":404},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_FIVE","enumLiteralValue":405},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_SIX","enumLiteralValue":406},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_SEVEN","enumLiteralValue":407},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_EIGHT","enumLiteralValue":408},
		{"enum1Text":"null","enum2Text":"null","enum3Text":"null","enum4Text":"ENUM_FOURHUNDRED_NINE","enumLiteralValue":409}]
```

3. Drop the reference topic and recreate the reference topic using the updated schema and data.
4. Update the enriched schema to reflect the new changes followed with the new enums to be translated.

Example:

```
"name": "f4_2_2",
"type": [
	"null",
	{
		"type": "array",
		"items": [
			"null",
			{
				"type": "record",
				"name": "ConnectDefault13",
				"fields": [
					{
						"name": "enum1Text",
						"type": [
							"null",
							"string",
                            "int"
						],
						"default": null
					},
					{
						"name": "enum2Text",
						"type": [
							"null",
							"string",
                            "int"
						],
						"default": null
					}
					,
					{
						"name": "enum3Text",
						"type": [
							"null",
							"string",
                            "int"
						],
						"default": null
					}
					,
					{
						"name": "enum4Text",
						"type": [
							"null",
							"string",
                            "int"
						],
						"default": null
					}
				]
			}
		]
	}
],
"default": null
```

5. Update the **fields.lst** to handle the changes.

```
	f4[*].f4_2[*].f4_2_2[*].enum1Text:ref1:enumLiteralValue
	f4[*].f4_2[*].f4_2_2[*].enum2Text:ref2:enumLiteralValue
	f4[*].f4_2[*].f4_2_2[*].enum3Text:ref3:enumLiteralValue
	f4[*].f4_2[*].f4_2_2[*].enum4Text:ref4:enumLiteralValue
```

6. Update the **streamer.yaml** file.

```
enrichment:
    refTableName: ref1,ref2,ref3,ref4
    refTableTopic: streams-ref1,streams-ref1,streams-ref1,streams-ref1
    refTableKey: enum1Text,enum2Text,enum3Text,enum4Text
    optionalEnrichFields: /home/openet/fields.lst
    enrichSchema: /home/openet/enriched_schema_ref_new.avsc
```

### Enrichment 5

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":true,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2002,"offerId":1002,"is_roaming":false,"status":"Deactive","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2003,"offerId":1003,"is_roaming":true,"status":"Suspend","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2004,"offerId":1004,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2005,"offerId":1005,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refOffers:offerName:offerName
      enrichStrategy: key
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"True","status":"Active","offerName":"Data10GB","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1002,"is_roaming":"False","status":"Deactive","offerName":"Data20GB","eventTime":1582838760000}
{"subscriberId":2003,"offerId":1003,"is_roaming":"True","status":"Suspend","offerName":"Data30GB","eventTime":1582838760000}
{"subscriberId":2004,"offerId":1004,"is_roaming":"False","status":"Active","offerName":"Data40GB","eventTime":1582838760000}
{"subscriberId":2005,"offerId":1005,"is_roaming":"False","status":"Active","offerName":"Data50GB","eventTime":1582838760000}
```

### Enrichment 6

**topic: streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":true,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2002,"offerId":1012,"is_roaming":false,"status":"Deactive","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2003,"offerId":1023,"is_roaming":true,"status":"Suspend","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2004,"offerId":1034,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2005,"offerId":1045,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffersRange
      refTableTopic: streams-ref-offers-range
      refTableKey: offerId:offerId_start:offerId_end
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refOffersRange:offerName:offerName
      enrichStrategy: range
```

**topic: streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"True","status":"Active","offerName": "Data10GB","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1012,"is_roaming":"False","status":"Deactive","offerName": "Data20GB","eventTime":1582838760000}
{"subscriberId":2003,"offerId":1023,"is_roaming":"True","status":"Suspend","offerName": "Data30GB","eventTime":1582838760000}
{"subscriberId":2004,"offerId":1034,"is_roaming":"False","status":"Active","offerName": "Data40GB","eventTime":1582838760000}
{"subscriberId":2005,"offerId":1045,"is_roaming":"False","status":"Active","offerName": "Data50GB","eventTime":1582838760000}
```

### Enrichment 7

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001:"offerId":100199:"is_roaming":true:"status":"Active":"eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2002:"offerId":101299:"is_roaming":false:"status":"Deactive":"eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2003:"offerId":102399:"is_roaming":true:"status":"Suspend":"eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2004:"offerId":103499:"is_roaming":false:"status":"Active":"eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2005:"offerId":104599:"is_roaming":false:"status":"Active":"eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffersRange
      refTableTopic: streams-ref-offer-range
      refTableKey: offerId[:4]:offerId_start:offerId_end
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refOffersRange:offerName:offerName
      enrichStrategy: range
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":100199,"is_roaming":"True","status":"Active","offerName":"Data10GB","eventTime":1582838760000}
{"subscriberId":2002,"offerId":101299,"is_roaming":"False","status":"Deactive","offerName":"Data20GB","eventTime":1582838760000}
{"subscriberId":2003,"offerId":102399,"is_roaming":"True","status":"Suspend","offerName":"Data30GB","eventTime":1582838760000}
{"subscriberId":2004,"offerId":103499,"is_roaming":"False","status":"Active","offerName":"Data40GB","eventTime":1582838760000}
{"subscriberId":2005,"offerId":104599,"is_roaming":"False","status":"Active","offerName":"Data50GB","eventTime":1582838760000}
```

### Enrichment 8

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":true,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2002,"offerId":1012,"is_roaming":false,"status":"Deactive","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2003,"offerId":1023,"is_roaming":true,"status":"Suspend","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2004,"offerId":1039,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2005,"offerId":1049,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refSubscribersMarket|refNpaNxx
      refTableTopic: streams-ref-subscribers-market|streams-ref-npa-nxx
      refTableKey: offerId|npanxx_start:npanxx_end
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refSubscribersMarket:offerName:offerName|offerId:refNpaNxx:offerName:offerName
      enrichStrategy: key,range
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"True","status":"Active","offerName":"MKTS1","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1012,"is_roaming":"False","status":"Deactive","offerName":"MKTS2","eventTime":1582838760000}
{"subscriberId":2003,"offerId":1023,"is_roaming":"True","status":"Suspend","offerName":"MKTS3","eventTime":1582838760000}
{"subscriberId":2004,"offerId":1034,"is_roaming":"False","status":"Active","offerName":"MKTN4","eventTime":1582838760000}
{"subscriberId":2005,"offerId":1045,"is_roaming":"False","status":"Active","offerName":"MKTN5","eventTime":1582838760000}
```

### Enrichment 9

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":true,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2002,"offerId":1012,"is_roaming":false,"status":"Deactive","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2003,"offerId":1023,"is_roaming":true,"status":"Suspend","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2004,"offerId":1055,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2005,"offerId":1061,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refNpaNxx|refSubscribersMarket
      refTableTopic: streams-ref-npa-nxx|streams-ref-subscribers-market
      refTableKey: npanxx_start:npanxx_end|offerId
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refNpaNxx:offerName:offerName|offerId:refSubscribersMarket:offerName:offerName
      enrichStrategy: range,key
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"True","status":"Active","offerName":"MKTN1","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1012,"is_roaming":"False","status":"Deactive","offerName":"MKTN2","eventTime":1582838760000}
{"subscriberId":2003,"offerId":1023,"is_roaming":"True","status":"Suspend","offerName":"MKTN3","eventTime":1582838760000}
{"subscriberId":2004,"offerId":1055,"is_roaming":"False","status":"Active","offerName":"MKTS4","eventTime":1582838760000}
{"subscriberId":2005,"offerId":1061,"is_roaming":"False","status":"Active","offerName":"MKTS5","eventTime":1582838760000}
```
### Enrichment 10

#### Example 1

**topic: streams-input**

``` bash
$ kafka-avro-console-producer --bootstrap-server localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichFields: offerId:refOffers:offerName:$h_offerName
      errorTopic: streams-error
```

**topic: streams-output**

``` 
Key: null
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": "Yes", "eventTime": 1582838760000}
Headers: {"offerName": "Data10GB"}

Key: null
Value: {"subscriberId": 2002, "offerId": 1002, "is_roaming": "No", "eventTime": 1582838760000}
Headers: {"offerName": "Data20GB"}

```

#### Example 2 

The following example uses header as the lookup key.

**topic: streams-input**

``` bash
kafka-avro-console-producer --bootstrap-server localhost:9092 --topic streams-input --property parse.headers=true --property value.schema="`cat etc/input.avsc`"
offerId:1001\t{"subscriberId":2001,"is_roaming":"Yes","eventTime":1582838760000}
offerId:1002\t{"subscriberId":2002,"is_roaming":"No","eventTime":1582838760000}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichFields: $h_offerId:refOffers:offerName:offerName
      errorTopic: streams-error
```

**topic: streams-output**

``` 
Key: null
Value: {"subscriberId": 2001, "is_roaming": "Yes", "eventTime": 1582838760000, "offerName": "Data10GB"}
Headers: {"offerId": 1001}

Key: null
Value: {"subscriberId": 2002, "is_roaming": "No", "eventTime": 1582838760000, "offerName": "Data20GB"}
Headers: {"offerId": 1002}

```

### Enrichment 11

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --bootstrap-server localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":true,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2002,"offerId":1012,"is_roaming":false,"status":"Deactive","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2003,"offerId":1023,"is_roaming":true,"status":"Suspend","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2004,"offerId":1039,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":2005,"offerId":1049,"is_roaming":false,"status":"Active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refSubscribersMarket|refNpaNxx
      refTableTopic: streams-ref-subscribers-market|streams-ref-npa-nxx
      refTableKey: offerId|npanxx_start:npanxx_end
      enrichFields: offerId:refSubscribersMarket:offerName:header.offerName|offerId:refNpaNxx:offerName:$h_offerName
      enrichStrategy: key,range
```

**topic:streams-output**

``` 
Key: null
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active", "eventTime": "2020-09-16 01:00:00+00:00"}
Headers: {"offerName": "MKTS1"}

Key: null
Value: {"subscriberId": 2002, "offerId": 1012, "is_roaming": false, "status": "Deactive", "eventTime": "2020-09-16 01:00:00+00:00"}
Headers: {"offerName": "MKTS2"}

Key: null
Value: {"subscriberId": 2003, "offerId": 1023, "is_roaming": true, "status": "Suspend", "eventTime": "2020-09-16 01:00:00+00:00"}
Headers: {"offerName": "MKTS3"}

Key: null
Value: {"subscriberId": 2004, "offerId": 1039, "is_roaming": false, "status": "Active", "eventTime": "2020-09-16 01:00:00+00:00"}
Headers: {"offerName": "MKTN4"}

Key: null
Value: {"subscriberId": 2005, "offerId": 1049, "is_roaming": false, "status": "Active", "eventTime": "2020-09-16 01:00:00+00:00"}
Headers: {"offerName": "MKTN5"}
```

### Enrichment 12

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"

{"subscriberId":101101,"offerId":1,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101202,"offerId":2,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101303,"offerId":3,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101404,"offerId":4,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101454,"offerId":4,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101350,"offerId":3,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101521,"offerId":5,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101559,"offerId":5,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      	refTableName: refOffersKeyRange
		refTableTopic: streams-ref-offers-key-range
		refTableKey: offerId&offerStart:offerEnd
		enrichSchema: /home/openet/enrichment.avsc
		enrichFields: offerId&subscriberId:refOffersKeyRange:offerName:offerName
		errorTopic: streams-error
		enrichStrategy: keyRange
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer

{"subscriberId":101101,"offerId":1,"is_roaming":true,"status":"active","offerName":"133GB","eventTime":1600218000000}
{"subscriberId":101202,"offerId":2,"is_roaming":true,"status":"active","offerName":"250GB","eventTime":1600218000000}
{"subscriberId":101303,"offerId":3,"is_roaming":true,"status":"active","offerName":"325GB","eventTime":1600218000000}
{"subscriberId":101404,"offerId":4,"is_roaming":true,"status":"active","offerName":"450GB","eventTime":1600218000000}
{"subscriberId":101454,"offerId":4,"is_roaming":true,"status":"active","offerName":"500GB","eventTime":1600218000000}
{"subscriberId":101350,"offerId":3,"is_roaming":true,"status":"active","offerName":"375GB","eventTime":1600218000000}
{"subscriberId":101521,"offerId":5,"is_roaming":true,"status":"active","offerName":"550GB","eventTime":1600218000000}
{"subscriberId":101559,"offerId":5,"is_roaming":true,"status":"active","offerName":"600GB","eventTime":1600218000000}
```

### Enrichment 13

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"

{"subscriberId":101101,"offerId":1001,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101202,"offerId":1002,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101303,"offerId":1045,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101404,"offerId":1055,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101125,"offerId":1,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101275,"offerId":2,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101350,"offerId":3,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
{"subscriberId":101380,"offerId":3,"is_roaming":true,"status":"active","eventTime":"2020-09-16 01:00:00+00:00"}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
		refTableName: refOffersKey|refOffersRange|refOffersKeyRange
		refTableTopic: streams-ref-offers|streams-ref-offers-range|streams-ref-offers-key-range
		refTableKey: offerId|offerId:offerId_start:offerId_end|offerId&offerStart:offerEnd
		enrichFields: offerId:refOffersKey:offerName:offerName|offerId:refOffersRange:offerName:offerName|offerId&subscriberId:refOffersKeyRange:offerName:offerName
		enrichSchema: /home/openet/enrichedKeyRange.avsc
		errorTopic: streams-errors
		enrichStrategy: key,range,keyRange
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer

{"subscriberId":101101,"offerId":1001,"is_roaming":true,"status":"active","offerName":"10GB","eventTime":1600218000000}
{"subscriberId":101202,"offerId":1002,"is_roaming":true,"status":"active","offerName":"20GB","eventTime":1600218000000}
{"subscriberId":101303,"offerId":1045,"is_roaming":true,"status":"active","offerName":"50GB","eventTime":1600218000000}
{"subscriberId":101404,"offerId":1055,"is_roaming":true,"status":"active","offerName":"60GB","eventTime":1600218000000}
{"subscriberId":101125,"offerId":1,"is_roaming":true,"status":"active","offerName":"133GB","eventTime":1600218000000}
{"subscriberId":101275,"offerId":2,"is_roaming":true,"status":"active","offerName":"300GB","eventTime":1600218000000}
{"subscriberId":101350,"offerId":3,"is_roaming":true,"status":"active","offerName":"375GB","eventTime":1600218000000}
{"subscriberId":101380,"offerId":3,"is_roaming":true,"status":"active","offerName":"400GB","eventTime":1600218000000}
```

### Enrichment 14

This section illustrates the `successCategory` and `errorCategory` configurations example. 

**Note:** `config/errorCategory` and `config/successCategory` are optional fields where categorization is performed based on the categories configured. 

The fields below will be added in the header as a part of the categorization.
```
{
    "_processedStageID": "app_id"+ "alias",
    "_categories": [ET4000,VT2000],
    "_categories_count": 1,0,-1 (default:1)
}
```

The `_processedStageID` header is added with the current "app_id + alias" when Enrichment fails and is removed if the record is successfully enriched when configured for reprocessing. 

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      enrichFields: offerId:refOffers:offerName:offerName
      errorTopic: streams-error
	  successCategory: VT03
      errorCategory: ET04
```

**topic:streams-error**

``` bash
$ kubectl exec -it kafkacat-76f54ddbf7-twf8j -- kcat -b odf-cluster-kafka-bootstrap:9092 -r http://odf-cluster-schema-registry:8081 -C -s value=avro -o beginning -f 'Headers: %h\nKey: %k\nValue: %s\n' -Z -t streams-error

Headers: _origin=input.csv,_origin-type=sftpfilestreamsource,_categories=ET04,_processedStageID=ngmstreamersessionenrichenrichment-123,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "eventTime": {"long": 1582838760000}, "_line": {"string": "2037,1037,false,Active,1582838760000"}, "_error": null}
Headers: _origin-type=sftpfilestreamsource,_origin=input.csv,_processedStageID=ngmstreamersessionenrichenrichment-123,_processing-count_ngmstreamerreprocess=,_stages=appId:ngmstreamerreprocess|Reprocess:2,_categories=ET04,_categories_count=0
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "eventTime": {"long": 1582838760000}, "_line": {"string": "2037,1037,false,Active,1582838760000"}, "_error": null}
Headers: _origin=input.csv,_origin-type=sftpfilestreamsource,_processing-count_ngmstreamerreprocess=,_stages=appId:ngmstreamerreprocess|Reprocess:2|Reprocess:0,_categories=VT03,_categories_count=-1
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "offerName": {"string": "Data20GB"}, "eventTime": {"long": 1582838760000}}

```
**topic:streams-output**

``` bash
$ kubectl exec -it kafkacat-76f54ddbf7-twf8j -- kcat -b odf-cluster-kafka-bootstrap:9092 -r http://odf-cluster-schema-registry:8081 -C -s value=avro -o beginning -f 'Headers: %h\nKey: %k\nValue: %s\n' -Z -t streams-output

Headers: _origin=input.csv,_origin-type=sftpfilestreamsource,_processing-count_ngmstreamerreprocess=,_stages=appId:ngmstreamerreprocess|Reprocess:2|Reprocess:0,_categories=VT03,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":2037}}
Value: {"subscriberId": {"int": 2037}, "offerId": {"int": 1037}, "is_roaming": {"boolean": false}, "status": {"string": "Active"}, "offerName": {"string": "Data20GB"}, "eventTime": {"long": 1582838760000}}
```

### Enrichment 15

**topic: streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000}
```

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      enrichFields: offerId:refOffers:offerName:offerName
      errorTopic: streams-error
```

Streamer will pause the processing of the input topics until the `streams-ref-offers` topic is fully synchronized,
up to a specific checkpoint. This checkpoint is known as a "high watermark," which is a technical term indicating the
latest data point reached at the start of processing. It ensures the streamer doesn't wait indefinitely but only until it
catches up to this predefined point, allowing for efficient and timely data processing.

**topic: streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
{"subscriberId":2001,"offerId":1001,"is_roaming":"Yes","eventTime":1582838760000, "offerName": "Data10GB"}
{"subscriberId":2002,"offerId":1002,"is_roaming":"No","eventTime":1582838760000, "offerName": "Data20GB"}
```

## Configuring Forwarding to a Stage or to a Specific topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:
* sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or
* sending the records to a specific stage downstream and skip stages in between.

`successDestination` is the topic or the stage that the records will be forwarded after the logic for this stage is completed.
`errorDestination` is the topic or the stage to forward the error records.

The syntax for forwarding to a stage is `$s_` followed by the alias of the stage that the records will be forwarded to.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich" and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: subscriberId
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: subscriberId:refOffers:offerName:offerName
      errorTopic: streams-error
      enrichStrategy: key
      successDestination: $s_route.2
      errorDestination: $s_enrich.2
    alias: enrich.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="ireland"
          destination: streams-route
      defaultDestination: streams-route-default
      errorTopic: streams-route-error
      mode: ROUTE
    alias: route.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="canada"
          destination: streams-route-2
      defaultDestination: streams-route-default-2
      errorTopic: streams-route-error-2
      mode: ROUTE
    alias: route.2
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers1
      refTableKey: subscriberId
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: subscriberId:refOffers:offerName:offerName
      errorTopic: streams-error1
      enrichStrategy: key
      successDestination: streams-enrichment-output
      errorDestination: streams-enrichment-error
    alias: enrich.2
```

In this example,
* the records that are successfully processed by `enrich.1` stage will be sent directly to `route.2` stage, `route.1` will be skipped.
* the error records will be sent directly to `enrich.2` stage, `route.1` and `route.2` will be skipped.
* the records that are successfully processed by `enrich.2` stage will be sent directly to the streams-enrichment-output topic.
* the error records will be sent directly to the streams-enrichment-error topic.
* `errorDestination` takes precedence over `errorTopic`. If both are configured, `errorTopic` is ignored.


## Configuring Lookup without Enrichment

The section describes on configuring only for lookup and without enrichment. 

* If the Streamer is configured to do a lookup in the ref data and the lookup can successfully find the corresponding ref data from the incoming records, the records will be forwarded to the successful destination (`successDestination`). 
  Otherwise, the records will be forwarded to all of the downstream stages or to the output topic if that is the last stage.
* If the Streamer is configured to do a lookup in the ref data and the lookup could not find the corresponding data from the incoming records, the records will then be forwarded to the error destination (`errorDestination`) or to the error topic. 
  If none of these are configured, the records will be dropped.

**Sample Streamer Configuration**

``` yaml
topology:
  - stage: Enrichment
    alias: enrich.1
    config:
      refTableName: reOffers
      refTableTopic: streams-ref-table-one
      refTableKey: siteId
      enrichFields: siteId:reOffers
      enrichStrategy: key
      successDestination: $s_enrich.2
      errorDestination: error-destination-topic
  - stage: Custom
    alias: custom.1
    config:
      script: /home/openet/custom-passthrough.js
  - stage: Enrichment
    alias: enrich.2
    config:
      refTableName: refSubscribers
      refTableTopic: streams-ref-table-two
      refTableKey: subscriberId
      enrichFields: subscriberId:refSubscribers
      enrichStrategy: key
      successDestination: success-destination-topic
      errorDestination: $s_enrich.3
  - stage: Custom
    alias: custom.2
    config:
      script: /home/openet/custom-passthrough.js
  - stage: Enrichment
    alias: enrich.3
    config:
      refTableName: refException
      refTableTopic: streams-ref-table-three
      refTableKey: subscriberId
      enrichFields: subscriberId:refException
      enrichStrategy: key
      successDestination: streams-output
      errorDestination: $s_enrich.4
  - stage: Enrichment
    alias: enrich.4
    config:
      refTableName: refSubscribersRange
      refTableTopic: streams-ref-table-four
      refTableKey: subscriberId:id_start:id_end
      enrichFields: subscriberId:refSubscribersRange
      enrichStrategy: range
      errorTopic: streams-error
  - stage: Custom
    alias: custom.3
    config:
      script: /home/openet/custom-passthrough.js
```

### Example Reference Data and Input

**topic:streams-ref-table-one**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-table-one
{"siteId":1001,"offerName":"Data10GB","entitlement":10000,"renewalDate":"28-09-2023","eventTime":1695897159000}
{"siteId":1002,"offerName":"Data20GB","entitlement":20000,"renewalDate":"28-09-2023","eventTime":1695897159000}
{"siteId":1003,"offerName":"Data30GB","entitlement":30000,"renewalDate":"28-09-2023","eventTime":1695897159000}
{"siteId":1004,"offerName":"Data40GB","entitlement":40000,"renewalDate":"28-09-2023","eventTime":1695897159000}
```

**topic:streams-ref-table-two**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-table-two
{"subscriberId":2001,"postcode":35500,"contract":"NULL","eventTime":1582838760000}
```

**topic:streams-ref-table-three**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-table-three
{"subscriberId":3020,"postcode":45500,"contract":"NULL","eventTime":1582838760000}
```

**topic:streams-ref-table-four**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-table-four
{"id_start":3025,"id_end":3035,"offerName":"Data30GB","entitlement":10000,"renewalDate":"22-09-2023","eventTime":1695979015000}
```

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat input.avsc`"
{"subscriberId":3005,"siteId":1111,"is_roaming":"false","status":"Active","eventTime":1695910705000}
{"subscriberId":2001,"siteId":1001,"is_roaming":"true","status":"Active","eventTime":1695910705000}
{"subscriberId":3020,"siteId":1002,"is_roaming":"false","status":"Deactive","eventTime":1695910705000}
{"subscriberId":3030,"siteId":1003,"is_roaming":"true","status":"Suspend","eventTime":1695910705000}
{"subscriberId":3040,"siteId":1004,"is_roaming":"false","status":"Active","eventTime":1695910705000}
```

In the following example,
* **record 1**: not found in `streams-ref-table-one`, it will be sent to `errorDestination` which is ***error-destination-topic***.
* **record 2**: successfully found in `streams-ref-table-one`, it will be sent to `successDestination` which is `$s_enrich.2`. If it is successfully found in `streams-ref-table-two`, it will be sent to `successDestination` which is ***success-destination-topic***.
* **record 3**: successfully found in `streams-ref-table-one`, it will be sent to `successDestination` which is `$s_enrich.2`. If it is not found in `streams-ref-table-two`, it will be sent to `errorDestination` which is `$s_enrich.3`. If it is successfully found in `streams-ref-table-three`, it will be sent to `successDestination` which is ***streams-output***.
* **record 4**: successfully found in `streams-ref-table-one`, it will be sent to `successDestination` which is `$s_enrich.2`. If it is not found in `streams-ref-table-two`, it will be sent to `errorDestination` which is `$s_enrich.3`. If it is not found in `streams-ref-table-three`, it will be sent to `errorDestination` which is `$s_enrich.4`. If it is successfully found in `streams-ref-table-four` and because there is no `successDestination` configured, the record will be sent downstream and will go through `$s_custom.3` and sent to the outputTopic, ***streams-output***.
* **record 5**: successfully found in `streams-ref-table-one`, it will be sent to `successDestination` which is `$s_enrich.2`. If it is not found in `streams-ref-table-two`, it will be sent to `errorDestination` which is `$s_enrich.3`. If it is not found in `streams-ref-table-three`, it will be sent to `errorDestination` which is `$s_enrich.4`. If it is not found in `streams-ref-table-four` and because there is no `errorDestination` configured, the record will be sent to errorTopic which is ***streams-error***.

**topic:error-destination**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic error-destination-topic
{"subscriberId":3005,"siteId":1111,"is_roaming":"false","status":"Active","eventTime":1695910705000}
```

**topic:success-destination**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic success-destination-topic
{"subscriberId":2001,"siteId":1001,"is_roaming":"true","status":"Active","eventTime":1695910705000}
```

**topic:streams-output**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output
{"subscriberId":3020,"siteId":1002,"is_roaming":"false","status":"Deactive","eventTime":1695910705000}
{"subscriberId":3030,"siteId":1003,"is_roaming":"true","status":"Suspend","eventTime":1695910705000}
```

**topic:streams-error**

``` bash
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-error
{"subscriberId":3040,"siteId":1004,"is_roaming":"false","status":"Active","eventTime":1695910705000}
```

## Enrichment Stage Built-in Functions for refTableKey Attribute

The built-in functions provide you with the ability to manipulate a given field before storing it as a key to the ref table. 
A built-in function is provided in the product and can be referenced with `$f_functionName`. 

The built-in functions that can be used for `refTableKey`: [functions with description](./stage_mapping_functions.md#available-built-in-functions). 
The arguments passed to a built-in function consist of constants (enclosed in single quotes), or an individual field within a record structure. The field will hold a single value and does not reference other data structures.

The Enrichment `refTableKey` supports usage of multiple functions, each field in the `refTableKey` can use one built-in function.

**Sample Streamer Configuration**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers|refOffers_range|refOffers_keyRange
      refTableTopic: streams-ref-offers|streams-ref-offers-range|streams-ref-offers-key-range
      refTableKey: $f_strSub(offerId,'4','4')|offerId:$f_stripLPad(offerId_start,'9'):$f_stripRPad(offerId_end,'9')|$f_cutPrefix('33', offerId)&$f_xlatStr(\offerStart\,\'90'\):$f_strPad(offerEnd,'0','5')
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: offerId:refOffers:offerName:offerName|offerId:refOffers_range:offerName:offerName|offerId&subscriberId:refOffers_keyRange:offerName:offerName
      errorTopic: streams-error
      enrichStrategy: key,range,keyRange
```

### Example Reference Data and Input

**topic:streams-ref-offers**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-offers
{"offerId": 99991001, "offerName": "Data500GB"}
{"offerId": 99991002, "offerName": "Data30GB"}
{"offerId": 99991003, "offerName": "Data40GB"}
```

**Note:** The `refTableKey` for this topic uses the substring built-in function: `$f_strSub(offerId,'4','4')`. It will take the `offerId` field and substring it, starting at index 4 and ends when the String is of size 4. In this example, the keys to the records will be 1001, 1002, 1003.

**topic:streams-ref-offers-range**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-offers-range
{"offerId_start": 9991001, "offerId_end": 1010999, "offerName": "Data10GB"}
{"offerId_start": 9991011, "offerId_end": 1020999, "offerName": "Data20GB"}
```

**Note:** The `refTableKey` for this topic uses the built-in functions: `offerId:$f_stripLPad(offerId_start,'9'):$f_stripRPad(offerId_end,'9')`. It will take the `offerId_start` field and strips all the '9' characters from the left and take the `offerId_end` field and strip all '9' characters from the right. In this example, the ranges will be 1001 to 1010, and 1011 to 1020.

**topic:streams-ref-offers-key-range**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-offers-key-range
{"offerId":331,"offerStart":9910000,"offerEnd":2,"offerName":"Data133GB"}
{"offerId":331,"offerStart":9920000,"offerEnd":3,"offerName":"Data166GB"}
```

**Note:** The `refTableKey` for this topic uses the built-in functions: `$f_cutPrefix('33', offerId)&$f_xlatStr(\offerStart\,\'90'\):$f_strPad(offerEnd,'0','5')`. It will take the `offerId` field and cut the '33' prefix, the key to the records will be '1'. It will take the `offerStart` field and replace all '9' characters with '0' characters, the ranges will be 10000 and 20000. It will take the `offerEnd` field and pad to the right adding '0' characters up until the String has size 5, the ranges will end in 20000 and 30000. In this example, the ranges will be 10000 to 20000, and 20000 to 30000.

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat input.avsc`"
{"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active"}
{"subscriberId": 2002, "offerId": 1012, "is_roaming": false, "status": "Deactive"}
{"subscriberId": 10000, "offerId": 1, "is_roaming":true, "status":"active"}
{"subscriberId": 9006, "offerId": 9006, "is_roaming": true, "status": "Suspend"}
```

In the following example,
* **record 1**: successfully found in `streams-ref-offers`, it will be sent to **streams-output** topic enriched with offerName set to Data500GB.
* **record 2**: successfully found in `streams-ref-offers-range`, it will be sent to **streams-output** topic enriched with offerName set to Data20GB.
* **record 3**: successfully found in `streams-ref-offers-key-range`, it will be sent to **streams-output** topic enriched with offerName set to Data133GB.
* **record 4**: not found in any the ref tables, it will be sent to  **streams-error** topic.


## Enrichment Stage Built-in Functions for enrichFields Attribute

The built-in functions for the `enrichFields` attribute provide you with the ability to manipulate a field from the incoming record (input topic) before checking if it matches a key to the ref table.

A built-in function is provided in the product and can be referenced with `$f_functionName`.
The built-in functions that can be used for enrichFields: [functions with description](./stage_mapping_functions.md#available-built-in-functions).

The usage of built-in functions is only supported for the key fields, where that being the fields that will be taken to compare with the keys to the ref tables. 
Using built-in function to manipulate the field to be added to the incoming record, which for example in the following configuration is `offerName`, is not supported. 
The Enrichment `enrichFields` supports usage of multiple functions, in case of using multiple strategies like the following example, or also in case the key is consisted of more than one field, each field can use one function.

**Sample Streamer Configuration**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers|refOffers_range|refOffers_keyRange
      refTableTopic: streams-ref-offers|streams-ref-offers-range|streams-ref-offers-key-range
      refTableKey: offerId|offerId:offerId_start:offerId_end|offerId&offerStart:offerEnd
      enrichSchema: /home/openet/enrichment.avsc
      enrichFields: $f_stripLPad(offerId,'8'):refOffers:offerName:offerName|$f_cutPrefix('888', offerId):refOffers_range:offerName:offerName|$f_stripLPad(offerId,'8')&$f_stripRPad(subscriberId,'8'):refOffers_keyRange:offerName:offerName
      errorTopic: streams-error
      enrichStrategy: key,range,keyRange
```

### Example Reference Data and Input

**topic:streams-ref-offers**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-offers
{"offerId": 1001, "offerName": "Data500GB"}
{"offerId": 1002, "offerName": "Data30GB"}
{"offerId": 1003, "offerName": "Data40GB"}
```

**topic:streams-ref-offers-range**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-offers-range
{"offerId_start": 1001, "offerId_end": 1010, "offerName": "Data10GB"}
{"offerId_start": 1011, "offerId_end": 1020, "offerName": "Data20GB"}
```

**topic:streams-ref-offers-key-range**

``` bash
$  kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-ref-offers-key-range
{"offerId":1,"offerStart":10000,"offerEnd":20000,"offerName":"Data133GB"}
{"offerId":1,"offerStart":20000,"offerEnd":30000,"offerName":"Data166GB"}
```

**topic:streams-input**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat input.avsc`"
{"subscriberId": 2001888, "offerId": 8881001, "is_roaming": true, "status": "Active"}
{"subscriberId": 2002888, "offerId": 8881012, "is_roaming": false, "status": "Deactive"}
{"subscriberId": 10000888, "offerId": 8881, "is_roaming":true, "status":"active"}
{"subscriberId": 9006888, "offerId": 8889006, "is_roaming": true, "status": "Suspend"}
```

In the following example,
* **record 1**: because we are using `$f_stripLPad(offerId,'8')` that removes the leading '8' characters and the offerId field used to check the reference data will be 1001. It is successfully found in `streams-ref-offers`, the record will be sent to **streams-output** topic enriched with offerName set to Data500GB.
* **record 2**: because we are using `$f_cutPrefix('888', offerId)` that removes the leading '8' characters and the offerId field used to check the reference data will be 1012. It is successfully found in `streams-ref-offers-range`, the record  will be sent to **streams-output** topic enriched with offerName set to Data20GB.
* **record 3**: because we are using `$f_stripLPad(offerId,'8')` that removes the leading '8' characters and the offerId field used to check the reference data will be 1. Because we are using `$f_stripRPad(subscriberId,'8')` all '8' characters from the right will be removed and subscriberId will be 10000. It is successfully found in `streams-ref-offers-key-range`, the record will be sent to **streams-output** topic enriched with offerName set to Data133GB.
* **record 4**: not found in any the ref tables, it will be sent to  **streams-error** topic.
