# Split Stage

The split stage allows you to split a record into multiple records. Split stage is used to break one record with an array field into multiple records with a similar schema but replacing the array with its element schema.

If the following record (**_input.json_**) is sent to a Split Streamer using `multipleUnitUsage.usedUnitContainer` as the split key, it will produce four records where the first one will be (**_first-output.json_**).

**input.json**

```json
{
  "subscriberId": "00001",
  "sessionId": "s0001",
  "multipleUnitUsage": [{
    "ratingGroup": 1,
    "usedUnitContainer": [{
      "serviceId": 7,
      "usage": 50000
    },{
      "serviceId": 10,
      "usage": 50000
    }]
  }, {
    "ratingGroup": 2,
    "usedUnitContainer": [{
      "serviceId": 7,
      "usage": 50000
    },{
      "serviceId": 10,
      "usage": 50000
    }]
  }]
}
```

**first-output.json**

```json
{
  "subscriberId": "00001",
  "sessionId": "s0001",
  "multipleUnitUsage": {
    "ratingGroup": 1,
    "usedUnitContainer": {
      "serviceId": 7,
      "usage": 50000
    }
  }
}
```

After the records are split if `onSplit` is provided as hookpoint, it will be called using `Record` ([`org.apache.kafka.streams.processor.api.Record`](https://kafka.apache.org/33/javadoc/org/apache/kafka/streams/processor/api/Record.html)) and `List<Record>` as the parameter.

## Example

In the following example, all of the input records with `multipleUnitUsage` are split into multiple records. If the record has no `multipleUnitUsage` field, it will send to the `errorDestination`.

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Split
    config:
      splitKeys: multipleUnitUsage
      errorDestination: streams-error
```

### Input

**Note:** The content of `multipleUnitUsage` is omitted, records are replaced by `{}` and arrays by `[]`.

| Key/offerId | Value                                                                                                                                  
| ----------- | -------------------------------------------------------------------------------------------------------------------------------------- 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","multipleUnitUsage": [{},{}],       "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","multipleUnitUsage": [{},{}],       "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3","multipleUnitUsage": [{}],          "eventTime":"2020-09-18 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","multipleUnitUsage": [{},{},{}],    "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1055        | `{"subscriberId":1005,"offerId":1055,"offerName":"MKTS5","multipleUnitUsage": [],            "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","multipleUnitUsage": [{},{},{},{}], "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1074        | `{"subscriberId":1007,"offerId":1074,"offerName":"MKTS7","multipleUnitUsage": [{}],          "eventTime":"2020-09-16 10:00:00+00:00"}` 


### Output

**Note:**  The content of `multipleUnitUsage` is omitted, records are replaced by `{}` and arrays by `[]`.

| Key/offerId | Value                                                                                                                         
| ----------- | ------------------------------------------------------------------------------------------------------------------------------ 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","multipleUnitUsage": {},   "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","multipleUnitUsage": {},   "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3","multipleUnitUsage": {},   "eventTime":"2020-09-18 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","multipleUnitUsage": {},   "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","multipleUnitUsage": {},   "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","multipleUnitUsage": {},   "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1055        | `{"subscriberId":1005,"offerId":1055,"offerName":"MKTS5","multipleUnitUsage": null, "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1074        | `{"subscriberId":1007,"offerId":1074,"offerName":"MKTS7","multipleUnitUsage": {},   "eventTime":"2020-09-16 10:00:00+00:00"}` 


### Example with Script

#### Example

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Split
    config:
      splitKeys: multipleUnitUsage
      script: /home/openet/hookpoints/hookpoint.js
```

**hookpoint.js**
```javascript
var UUID = Java.type('java.util.UUID');
function onSplit(_originalRecords_, _splittedRecords) {
    var _id = UUID.randomUUID().toString();
    for (var i = 0; i < _splittedRecords.size(); i++) {

        // add correlation id
        var headers = _splittedRecords.get(i).headers();
        headers.add('CORRELATION_ID', _id.getBytes());

        // update record
        var record = _splittedRecords.get(i).value();
        var multipleUnitUsage = record.get('multipleUnitUsage');
        if (multipleUnitUsage) {
          var ratingGroup = multipleUnitUsage.get('ratingGroup');
          record.put('offerName', record.get('offerName') + '-' + ratingGroup);
        }
    }
    return _splittedRecords;
}
```

### Input

**Note:**  The content of `multipleUnitUsage` is omitted, records are replaced by `{}` and arrays by `[]`.

| Key/offerId | Value                                                                                                                                  
| ----------- | -------------------------------------------------------------------------------------------------------------------------------------- 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","multipleUnitUsage": [{},{}],       "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","multipleUnitUsage": [{},{}],       "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3","multipleUnitUsage": [{}],          "eventTime":"2020-09-18 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4","multipleUnitUsage": [{},{},{}],    "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1055        | `{"subscriberId":1005,"offerId":1055,"offerName":"MKTS5","multipleUnitUsage": [],            "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6","multipleUnitUsage": [{},{},{},{}], "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1074        | `{"subscriberId":1007,"offerId":1074,"offerName":"MKTS7","multipleUnitUsage": [{}],          "eventTime":"2020-09-16 10:00:00+00:00"}` 


### Output

**Note:**  The content of `multipleUnitUsage` is omitted, records are replaced by `{}` and arrays by `[]`.

| Key/offerId | Value                                                                                                                           
| ----------- | -------------------------------------------------------------------------------------------------------------------------------- 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1-1","multipleUnitUsage": {},   "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1-2","multipleUnitUsage": {},   "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2-1","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2-2","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3-3","multipleUnitUsage": {},   "eventTime":"2020-09-18 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4-1","multipleUnitUsage": {},   "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4-2","multipleUnitUsage": {},   "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1034        | `{"subscriberId":1004,"offerId":1034,"offerName":"MKTS4-3","multipleUnitUsage": {},   "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1055        | `{"subscriberId":1005,"offerId":1055,"offerName":"MKTS5",  "multipleUnitUsage": null, "eventTime":"2020-09-14 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6-1","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6-2","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6-3","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1061        | `{"subscriberId":1006,"offerId":1061,"offerName":"MKTS6-4","multipleUnitUsage": {},   "eventTime":"2020-09-15 01:00:00+00:00"}` 
| 1074        | `{"subscriberId":1007,"offerId":1074,"offerName":"MKTS7-1","multipleUnitUsage": {},   "eventTime":"2020-09-16 10:00:00+00:00"}` 


### Example with field path

#### Example

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Split
    config:
      splitKeys: multipleUnitUsage.usedUnitContainer
```

### Input

**Note:**  The content of `multipleUnitUsage` is omitted, records are replaced by `{}` and arrays by `[]`.

| Key/offerId | Value                                                                                                                                       
| ----------- | --------------------------------------------------------------------------------------------------------------------------------------------- 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1","multipleUnitUsage": [{},{[{}]}],         "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2","multipleUnitUsage": [{[{}]},{[{}, {}]}], "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3","multipleUnitUsage": [{[{},{}]}],         "eventTime":"2020-09-18 01:00:00+00:00"}` 


### Output

**Note:**  The content of `multipleUnitUsage` is omitted, records are replaced by `{}` and arrays by `[]`.

| Key/offerId | Value                                                                                                                           
| ----------- | ------------------------------------------------------------------------------------------------------------------------------- 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1-1","multipleUnitUsage": {},   "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1001        | `{"subscriberId":1001,"offerId":1001,"offerName":"MKTS1-2","multipleUnitUsage": {},   "eventTime":"2020-09-16 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2-1","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2-2","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1012        | `{"subscriberId":1002,"offerId":1012,"offerName":"MKTS2-2","multipleUnitUsage": {},   "eventTime":"2020-09-17 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3-3","multipleUnitUsage": {},   "eventTime":"2020-09-18 01:00:00+00:00"}` 
| 1023        | `{"subscriberId":1003,"offerId":1023,"offerName":"MKTS3-3","multipleUnitUsage": {},   "eventTime":"2020-09-18 01:00:00+00:00"}` 

## Split Stage with successDestination and errorDestination

The split stage allows you to split a record into multiple records.

In the following example, all of the input records with `multipleUnitUsage` are split into multiple records. If the record has no `multipleUnitUsage` field, it will send to `errorDestination`.

### Example

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Split
    alias: SplitStage
    config:
      splitKeys: multipleUnitUsage
      successDestination: streams-input           ## redirect to a topic
      errorDestination: $s_SplitAlternativeStage  ## redirect to an alternative split stage
  - stage: Split
    alias: SplitAlternativeStage
    config:
      splitKeys: muu
```