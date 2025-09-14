# Deduplication Stage

Deduplication is a stage that discards duplicate records from the input stream. In the following simplified example, duplicate records are detected based on an event ID. The event ID is configured using the lookupKeys with fields from the record value. 

The deduplication stage remembers known event IDs in an associated window state store, which automatically purges or expires the event IDs from the store after a certain amount of time has passed. 
This will prevent the store from growing indefinitely. If lookupKeys are not configured, then the record key is used. 

**Important:** Records must be inserted into the Input topic used for deduplication with correctly configured keys. 
This is because records with the same keys will go into the same partition, and deduplication will be done at the partition level.

## Configuration Examples 

**Simple configuration:**

Use the `f1` key field to filter any records received with the same value within a 30-minute window. 

After 30 minutes, when the first record received is not duplicated, any records received with the same value for the key will refresh within the 30-minute window. 

``` yaml
topology:
  - stage: Deduplication
    config:    
      windowSize: 30m
      lookupKeys: f1
      storeName: streams-dedup-store
```

**Configuration onDuplicate Hookpoint:**

In the following example, the `sample.js` script provided contains the onDuplicate hookpoint.
When a duplicate record is found, use the onDuplicate hookpoint to customize the deduplication stage behavior.

The onDuplicate hookpoint appends to a file of the duplicate record.

``` yaml
topology:
  - stage: Deduplication
    config:
      script: /home/openet/sample.js    
      windowSize: 30m
      lookupKeys: f1
      storeName: streams-dedup-store
```

``` javascript
function onDuplicate(_eventId, _key, _avr, _properties) {
    var FileWriter = Java.type('java.io.FileWriter')
    var SimpleDateFormat = Java.type('java.text.SimpleDateFormat')
    var Date = Java.type('java.util.Date')
    var file = new FileWriter('/home/openet/duplicate.txt', true)
    var sdf = new SimpleDateFormat('yyyy/MM/dd HH:mm:ss')
    file.write(_properties.get('user'))
    file.write(' - ')
    file.write(sdf.format(new Date))
    file.write(' - ')
    file.write(_avro.toString())
    file.write('\n')
    file.close()
}
```

**Configuration with the predicate, compare a field with a literal:**

In addition to the `f1` value field, ensure the predicate is 'true' to consider the record as a duplicate.

``` yaml
topology:
  - stage: Deduplication
    config:
      windowSize: 30m
      lookupKeys: f1
      predicate: f1 == "A"
      storeName: streams-dedup-store
```

**Configuration with the predicate, compare a field with another field:**

``` yaml
topology:
  - stage: Deduplication
    config:
      windowSize: 30m
      lookupKeys: f1
      predicate: f1 == f2
      storeName: streams-dedup-store
```

**Configuration with the predicate, compare fields with stored values from the state store:**

``` yaml
topology:
  - stage: Deduplication
    config:
      windowSize: 30m
      lookupKeys: f1
      predicate: f2 != store$f2
      storeName: streams-dedup-store
```

**Configuration with the predicate, compare fields with stored values from the state store, errorTopic and duplicationTopic:**

``` yaml
topology:
  - stage: Deduplication
    config:
      windowSize: 30m
      lookupKeys: f1
      predicate: f2 != store$f2
      storeName: streams-dedup-store
      duplicateTopic: streams-duplicate
      errorTopic: streams-duplicate-error
```

**Configuration with successCategory, errorCategory, and duplicateCategory:**

**Note:** The `config/duplicateCategory`, `config/errorCategory`, and `config/successCategory` are optional fields. Categorization will be performed based on the categories configured. 

The following fields will be added in the header as a part of the categorization.

```
{
    "_processedStageID": "app_id"+ "alias",
    "_categories": [ET4000,VT2000],
    "_categories_count": 1,0,-1 (default:1)
}
```

The `_processedStageID` header is added with the current "app_id + alias" if deduplication fails and is removed when the record is successfully processed.

``` yaml
topology:
  - stage: Deduplication
    config:
      windowSize: 30m
      lookupKeys: f1
      storeName: streams-dedup-store
      duplicateTopic: streams-duplicate
      errorTopic: streams-duplicate-error
      successCategory: SC01
      errorCategory: EC01
      duplicateCategory: DC01
```

## Configuring Forwarding to a Stage or a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:
* sending the records directly to a topic after the logic for this stage has been completed, skipping all the downstream stages, or
* sending the records to a specific stage downstream and skipping the stages in between.

`successDestination` is the topic or stage to which the records will be forwarded after the logic for this stage is completed.
`errorDestination` is the topic or stage to which the error records will be forwarded.

The syntax for forwarding to a stage is `$s_` followed by the `alias` of the stage to which the records will be forwarded.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent and child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Deduplication
    config:
      windowSize: 5s
      lookupKeys: subscriberId
      storeName: streams-dedup-store
      successDestination: $s_route.2
      errorDestination: $s_dedup.2
    alias: dedup.1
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
  - stage: Deduplication
    config:
      windowSize: 5s
      lookupKeys: subscriberId
      storeName: streams-dedup-store-2
      successDestination: streams-dedup-output
      errorDestination: streams-dedup-error-2
    alias: dedup.2
```

In this example,
* the records that are successfully processed by `dedup.1` stage will be sent directly to `route.2` stage, `route.1` will be skipped.
* the error records will be sent directly to `dedup.2` stage, `route.1` and `route.2` will be skipped.
* the records that are successfully processed by `dedup.2` stage will be sent directly to the streams-dedup-output topic.
* the error records will be sent directly to the streams-dedup-error-2 topic.
* the `errorDestination` takes precedence over the `errorTopic`. If both are configured, the `errorTopic` is ignored.

### Deduplication Stage Built-in Functions for lookupKeys Attribute

Built-in functions allow you to modify the lookupKeys attribute to identify a duplicate event.
A built-in function is provided in the product and can be referenced with `$f_functionName`.

Only built-in functions that return String can be used for lookupKeys: [functions with description](./stage_mapping_functions.md#available-built-in-functions).
The field will hold a single value and not reference other data structures.

Deduplication lookupKeys supports the usage of multiple functions.

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
appId: ngmstreamerroute
inputTopics: 
  - streams-input
outputTopic: streams-output
stateDir: /tmp/kafka-streams
topology:
  - stage: Deduplication
    config:
      script: /home/openet/hookpoint.js
      windowSize: 1m
      lookupKeys: $f_strCat(f1,'abc'),f2,$f_cutPrefix('cc',f3,'true'),$f_toLower(f2)
      errorTopic: streams-duplicate-error
      duplicateTopic: streams-duplicate
      storeName: streams-dedup-store
```

### Deduplication Stage Headers Support

Headers can be used in the `lookupKeys`, `predicate` configuration parameters, and the `onDuplicate` hookpoint. For hookpoint, the `enableHeaders=true` parameter should be set. 
The built-in functions are not supported for headers in these parameters.

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
appId: ngmstreamerroute
inputTopics: 
  - streams-input
outputTopic: streams-output
stateDir: /tmp/kafka-streams
topology:
  - stage: Deduplication
    config:
      enableHeaders: true
      script: /home/openet/hookpoint.js
      windowSize: 1m
      lookupKeys: $h_position
      predicate: $h_cat != store$$h_cat
      errorTopic: streams-duplicate-error
      duplicateTopic: streams-duplicate
      storeName: streams-dedup-store
```

**onDuplicate**

```
function onDuplicate(_key, _record) {
    var valueBytes = _record.headers().lastHeader("position").value();
    var valueString = new java.lang.String(valueBytes, java.nio.charset.StandardCharsets.UTF_8);
    var FileWriter = Java.type('java.io.FileWriter')
    var file = new FileWriter('/home/openet/duplicate.txt', true)
    file.write('header is: ' + valueString)
    file.write(' Name is: ' + _record.value().get('firstName'))
    file.write('\n')
    file.close()
}
```
