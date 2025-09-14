# ANDF Hookpoints

The following hookpoints are supported. In all the Streamer stages, you can invoke the built-in function as shown in the following configurations for each stage.

## Supported Engines

Streamer supports **GraalVM.js** (`GRAALVMJS`) and Nashorn (`NASHORN`) as the Javascript hook point engines. The hook point engine can be selected at the Streamer or Stage level. 
Some hook points does not support GraalVM.js. Nashorn is the default script engine. 

In the following example, **GraalVM.js** is selected as the default engine for all stages and Nashorn is used for Custom stages.

```yaml
bootstrapServers: kafka:9092
schemaRegistryUrl: http://schema-registry:8081
inputTopics:
    - streams-input
outputTopic: streams-output
scriptEngine: GRAALVMJS
topology:
  - stage: Custom
    scriptEngine: NASHORN
    config:
      script: |
        function onCustom(_stream) {
            // do something
            return _stream;
        }
  - stage: Aggregation
    config:
      script: |
         function defineKeyMapper(_key, _value, _properties) {
             // implement key mapper
         }
         function defineAggregator(_key, _value, _aggregate, _properties) {
             // implement aggregator
         }
         function defineReporter(_aggregate, _output, _properties) {
             // implement reporter
         }
```

### Handling Number Formats in Avro

JavaScript does not differentiate between number types (`long`, `double`, `float` or `integer`), treating all numbers as floating-point. 
This can cause instability in the hook points as Avro's [`GenericRecord`](https://avro.apache.org/docs/1.7.6/api/java/org/apache/avro/generic/GenericRecord.html)
validates the numbers according to the provided Schema, which can specify different types of numbers.

To avoid runtime errors, use `SafeNumberGenericRecord` to ensure the correct number type. `com.openet.odf.streamer.impl.utils.SafeNumberGenericRecord` is an extension of 
[`GenericRecord`](https://avro.apache.org/docs/1.7.6/api/java/org/apache/avro/generic/GenericRecord.html) and can be instantiated with a `Schema` or a `GenericRecord`.

See the following example on how to use `SafeNumberGenericRecord`.

```javascript
function or(value, orValue) {
    if (value == null) {
        return orValue;
    } else {
        return value;
    }
}

var SafeNumberGenericRecord = Java.type('com.openet.odf.streamer.impl.utils.SafeNumberGenericRecord');
var Schema = Java.type('org.apache.avro.Schema');

function ensureRecord(_schema) {
    if (_schema.getType() == Schema.Type.RECORD) {
        return _schema;
    } else if (_schema.getType() == Schema.Type.UNION) {
        return _schema.getTypes()
                     .stream()
                     .filter(function(s) { return s.getType() == Schema.Type.RECORD;})
                     .findFirst()
                     .orElseThrow(function(){ return new IllegalStateException("Not a schema field");});
    } else {
        throw new IllegalStateException("Schema is not a record");
    }
}

function defineAggregator(_key, _value, _aggregate) {
    _aggregate.put('f1', _value.get('f1'));
    _aggregate.put('f2', _value.get('f2'));
    _aggregate.put('f3', _value.get('f3'));
    _aggregate.put('v1', or(_aggregate.get('v1'), 0) + _value.get('v1'));
    _aggregate.put('v2', or(_aggregate.get('v2'), 0) + _value.get('v2'));
    var _complexAgg = _aggregate.get('complex');
    if (!_complexAgg) {
        _complexAgg = new SafeNumberGenericRecord(ensureRecord(_aggregate.getSchema().getField('complex').schema()));
    }
    var _complexValue = _value.get('complex');
    if (_complexValue != null) {
        _complexAgg.put('v1', or(_complexAgg.get('v1'), 0) + _complexValue.get('v1'));
        _complexAgg.put('v2', or(_complexAgg.get('v2'), 0) + _complexValue.get('v2'));
    }
    _aggregate.put('complex', _complexAgg);
    return _aggregate;
}

function defineReporter(_aggregate, _output) {
    _output.put('f1', _aggregate.get('f1'));
    _output.put('f2', _aggregate.get('f2'));
    _output.put('f3', _aggregate.get('f3'));
    _output.put('v1', _aggregate.get('v1'));
    _output.put('v2', _aggregate.get('v2'));
    _output.put('complex', _aggregate.get('complex'));
    return _output;
}
```

* If `SafeNumberGenericRecord` is instantiated using a `GenericRecord`, it will use the given value.
* If `SafeNumberGenericRecord` is instantiated using a `Schema`, it will create a new `GenericRecord`, and its values can be set into another `GenericRecord` or it can be returned by the hook point.

```javascript
var safeRecord = new SafeNumberGenericRecord(unsafeRecord);
safeRecord.put('v1', 2.5); // 2.5 will be cast to the type specified in the schema
value.put('valueKey', safeRecord); // Or use unsafeRecord


var safeRecord = new SafeNumberGenericRecord(unsafeRecord.schema()); // create a new empty Generic Record
safeRecord.put('v1', 2.5); // 2.5 will be cast to the type specified in the schema
                           // Other values of unsafeRecord will be ignored 
value.put('valueKey', safeRecord); // Do not use unsafeRecord
```

## Deduplication

### onDuplicate

To handle the duplicate events. For example, writing it to a file.

| Function Name  | Input                                                     | Output (Return Value) | Mandatory | Supported Engines   | 
| -------------- | --------------------------------------------------------- | --------------------- | --------- | ------------------- |
| `onDuplicate`  | Event ID, Key, Avro data structure, and Custom Properties | None                  | No        | GraalVM.js, Nashorn |

**Example**

``` javascript
function onDuplicate(_eventId, _key, _avro, _properties) {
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

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onDuplicate(_eventId, _key, _avro, _properties) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for onDuplicate
}
```

## Custom

### onCustom

Performs any transformation, stateless, and stateful on the stream. 

**Note:** `scriptMapKeyType` will not affect this script.

| Function Name | Input               | Output (Return Value)  | Mandatory  | Supported Engines|
| ------------- | ------------------- | ---------------------- | ---------  | ---------------- |
| `onCustom`    | KStream, Properties | KStream                | No         | Nashorn          |

**Example**

``` javascript
function onCustom(_stream, _properties) {
  return _stream.through(_properties.getProperty("otherStream"))
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onCustom(_stream, _properties) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for onCustom
}
```

## Correlation

### defineCorrelation

Performs any correlation between two streams. One of them will be the previous Stage or the main topic, the other will be the topic defined on `config/left/source` or `config/right/source`.

**Note:** `scriptMapKeyType` will not affect this script.

| Function Name       | Input                                                           | Output (Return Value) | Mandatory | Supported Engines |
| ------------------- | --------------------------------------------------------------- | --------------------- | --------- | ----------------- |
| `defineCorrelation` | Left Stream, Right Stream, Default Stream Serde, and Properties | KStream               | Yes       | Nashorn           |

```javascript
function defineCorrelation(_leftStream, _rightStream, _defaultValueSerde, _properties) {
    return _leftStream.leftJoin(_rightStream,
                                valueJoiner, // any javascript function that receive two 
                                             // GenericRecord as arguments and return one 
                                             // GenericRecord.
                                JoinWindows.of(Duration.ofMinutes(10)),
                                StreamJoined.with(Serdes.String(), _defaultValueSerde, _defaultValueSerde));
}
```

### onCorrelation

Performs any transformation on the record after the correlation happens. This function can also be used for filter results. If it returns `null`, the value is removed from downstream.

| Function Name       | Input                                                                                                                                        | Output (Return Value) | Mandatory  | Supported Engines   |
| ------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- | --------------------- | ---------  | ------------------- |
| `onCorrelation`     | Key, Value, Properties, and Headers (the Headers object, this is an optional parameter, it can be used to perform record header enrichment). | Avro or Null          | No         | GraalVM.js, Nashorn |

```javascript
function onCorrelation(_key, _value, _properties, _headers) {
    // It should return a GenericRecord
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onCorrelation(_key, _value, _properties, _headers) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for onCorrelation
}
```

## Aggregation

### defineKeyMapper

Customizes the key used to group the records before aggregation.

| Function Name     | Input                                           | Output (Return Value)  | Mandatory | Supported Engines   |
| ----------------- | ----------------------------------------------- | ---------------------- | --------- | ------------------- |
| `defineKeyMapper` | Key in topic, Value in topic (Avro), Properties | String                 | No        | GraalVM.js, Nashorn |

**Example**

``` javascript
function defineKeyMapper(_key, _value, _properties) {
  return _key
}
```

### defineInitializer

Sets up the initial aggregation result when a new key is found.

| Function Name       | Input                        | Output (Return Value) | Mandatory | Supported Engines   |
| ------------------- | ---------------------------- | --------------------- | --------- | ------------------- |
| `defineInitializer` | Aggregate (Avro), Properties | Avro                  | No        | GraalVM.js, Nashorn |

**Example**

``` javascript
function defineInitializer(_aggregate, _properties) {
  var HashMap = Java.type('java.util.HashMap')
  _aggregate.put('m1', new HashMap())
  return _aggregate
}
```

### defineAggregator

Perform additional aggregations.

| Function Name      | Input                                                    | Output (Return Value) | Mandatory | Supported Engines   |
|------------------- | -------------------------------------------------------- | --------------------- | --------- | ------------------- |
| `defineAggregator` | Key, Value in topic (Avro), Aggregate (Avro), Properties | Avro                  | No        | GraalVM.js, Nashorn |

**Example**

``` javascript
function defineAggregator(_key, _value, _aggregate, _properties) {
  var f1 = _value.get('f1')
  var f2 = _value.get('f2')
  var v1 = _value.get('v1')
  var v2 = _value.get('v2')
  var subAggr = _aggregate.get('m1')
  var Utf8 = Java.type('org.apache.avro.util.Utf8')
  var subAggrKey = new Utf8('{' + f1 + ',' + f2 + '}')
  var subAggrVal = subAggr.get(subAggrKey)
  if (subAggrVal == null) {
    var schema = _aggregate.getSchema().getField('m1').schema().getTypes().get(1).getValueType()
    var GenericData = Java.type('org.apache.avro.generic.GenericData')
    var avro = new GenericData.Record(schema)
    avro.put('f1', f1)
    avro.put('f2', f2)
    avro.put('v1', v1)
    avro.put('v2', v2)
  }
  else {
    var avro = subAggrVal
    avro.put('v1', avro.get('v1') + v1)
    avro.put('v2', avro.get('v2') + v2)
  }
  subAggr.put(subAggrKey, avro)
  _aggregate.put('m1', subAggr)
  return _aggregate
}
```

**Note:** For session aggregation, if gracePeriod is enabled, you can use the "Aggregate" internal functions to fulfill their logic. If gracePeriod is not defined, the following internal functions will not be available in the hookpoint js script.

| \_aggregate function | Purpose                                                                                     
| -------------------- | ------------------------------------------------------------------------------------------- 
| `extendGrace`        | Extends the grace period for a particular session when a record is within the grace period. 
| `isGraceActive`      | Returns 'true' or 'false' whether gracePeriod is enabled.                                   
| `isGraceExtended`    | Returns 'true' or 'false' whether extendGrace is enabled.                                   

**Example**

``` javascript
function defineAggregator(_key, _value, _aggregate, _properties) {
   
  # if grace period is defined and more than 0, extend gracePeriod for this session when record came within grace period.
  if (_aggregate.isGraceActive()) {
      _aggregate.extendGrace()
  }
  return _aggregate
}
```

### defineReporter

Re-structure the records according to the output schema.

| Function Name    | Input                                       | Output (Return Value) | Mandatory                             | Supported Engines   |
| ---------------- | ------------------------------------------- | --------------------- | ------------------------------------- | ------------------- |
| `defineReporter` | Aggregate (Avro), Output (Avro), Properties | `List<Avro>`          | Yes (when outputSchema is configured) | GraalVM.js, Nashorn |

**Example**

``` javascript
function defineReporter(_aggregate, _output, _properties) {
  var b1 = ''
  var subAggr = _aggregate.get('m1')
  subAggr.forEach(function(k,v) {
    b1 += v.get('f1') + '|' +
          v.get('f2') + '|' +
          v.get('v1') + '|' +
          v.get('v2') + ';'
  })
  _output.put('b1', b1)
  _output.put('f1', _aggregate.get('f1'))
  _output.put('f2', _aggregate.get('f2'))
  _output.put('v1', _aggregate.get('v1'))
  _output.put('v2', _aggregate.get('v2'))
  return _output
}
```

This hookpoint is also able to return a list of records by structuring the record one by one using `nextRecord()`. 

**Example**

``` javascript
function defineReporter(_aggregate, _output, _properties) {
   // skip writing to output topic
   if (_aggregate.get('f1') == 'Z'){
       return null;
   }
   // first record
    _output.put('f1', _aggregate.get('f1'))
    _output.put('v1', _aggregate.get('v1'))
 
    // point _output to next new GenericRecord object
    _output = _output.nextRecord()
 
   // second record
    _output.put('f1', _aggregate.get('f1'))
    _output.put('v1', _aggregate.get('v1')*2)
    return _output
  }
```

### onPurge

When a record is consumed by the streamer aggregation stage and the purge predicate evaluates to 'true', a hookpoint onPurge is invoked if configured. 

Passed into `onPurge` if the state store entry matches the key, and the record returned from `onPurge` is persisted to the state store.

`onPurge` will be invoked if defined once when the purge predicate evaluates to 'true' and will not be invoked again for the duration of the purgeGracePeriod.
purgeValueChange configuration will be ignored when `onPurge` is defined.

**Options:**
* returns the aggregating value with aggregate functions applied, as is. (`_newAggr`)
* returns the updated aggregating value by referring to the previous aggregating value. (`_newAggr + _oldAggr`)
* returns the updated previous aggregating value by referring to the current value. (`_oldAggr + value`)

| Function Name | Input                                                                                                               | Output (Return Value) | Mandatory  | Supported Engines   |
|---------------|---------------------------------------------------------------------------------------------------------------------|-----------------------|----------- | ------------------- |
| `onPurge`     | ```_value (from topic in Avro), _oldAggr (aggregate from state store), _newAggr (oldAggr  + _value), Properties```  | newAggr               | No         | GraalVM.js, Nashorn |

**Note:** Only supported for BillCycle and TimeWindow aggregation.

**Example**

``` javascript
function onPurge(_value, _oldAggr, _newAggr, _properties) {
  _newAggr.put('c1', _properties.getProperty('key'))
  return _newAggr
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onPurge(_value, _oldAggr, _newAggr, _properties) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for onPurge
}
```

## Re-Sequencing

### defineComparator

Redefine the comparator or sequencer.

| Function Name      | Input                                                                                                      | Output (Return Value)                                                                                                   | Mandatory                           | Supported Engines   |
|--------------------|------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------|------------------------------------ | ------------------- |
| `defineComparator` | * `_left`—the first argument to be compared. * `_right`—the second argument to be compared, `Properties`. | negative integer, zero, or a positive integer as the first argument is less than, equal to, or greater than the second. | Yes (when sortKeys is not defined)   | GraalVM.js, Nashorn |

**Example**

``` javascript
function defineComparator(_left, _right, _properties) {
   return _left.get('f1') < _right.get('f1') ? -1 : (_left.get('f1') == _right.get('f1') ? 0 : (_left.get('f1') == null ? -1 : 1));
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function defineComparator(_left, _right, _properties) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for defineComparator
}
```

## Enrichment

### defineLookup

Redefine the lookup.

| Function Name   | Input                                                                                                                                                                                                 | Output (Return Value) | Mandatory                                                         | Supported Engines   |
|---------------- |------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------- | ----------------------------------------------------------------- | ------------------- |
| `defineLookup`  | key, value in topic (Avro), store (maps object to all reference tables), Properties, headers (the Headers object, this is an optional parameter, it may be used to perform record header enrichment). | Avro                  | Yes (when enrichFields and optionalEnrichFields are not defined). | GraalVM.js, Nashorn |

**Examples**

``` javascript
function defineLookup(_key, _value, _stores, _properties) {
  var lookupKey = _value.get('f2').toString()
  var refA = _stores.get('refA')
  var refData = refA.get(lookupKey)
  var refVal = refData.get('f1')
  _value.put('f3', refVal)
  return _value
}
```

``` javascript
function defineLookup(_key, _value, _stores, _properties, _headers) {
  var lookupKey = _value.get('f2').toString()
  var refA = _stores.get('refA')
  var refData = refA.get(lookupKey)
  var refVal = refData.get('f1')
  _headers.add('f3', refVal.toString().getBytes())
  return _value
}
```

For the `range` strategy, you will receive from the store a Java class, `java.util.TreeMap`. 
The methods can be used in the custom hookpoint but there are limitations—you cannot get the `keyStart` and `keyEnd` names from the store in code.
You must use them as literals.

The following script is a simple range strategy logic implemented with the hookpoint (`refTableName: refOffersRange`, `refTableKey: offerId:offerId_start:offerId_end`):

``` javascript
function defineLookup(_key, _value, _stores, _properties) {
    var lookupKey = _value.get('offerId').toString()
    // We are going to compare as numbers in Javascript
    var lookupKeyNumber = +_value.get('offerId')
    
    // Get ref table from stores 
    var refOffersRange = _stores.get('refOffersRange')
    
    // Get value from ref table where offerId_start = lookupKey
    // var refDataValue = refOffersRange.get(lookupKey)
    
    // Get Entry<K, V> from ref table where offerId_start >= lookupKey with the lowest offerId_start
    // var refDataEntry = refOffersRange.ceilingEntry(lookupKey)

    // Get Entry<K, V> from ref table where offerId_start > lookupKey with the lowest offerId_start
    // var refDataEntry = refOffersRange.higherEntry(lookupKey)
        
    // Get Entry<K, V> from ref table where offerId_start < lookupKey with the highest offerId_start
    // var refDataEntry = refOffersRange.lowerEntry(lookupKey)
        
    // Get Entry<K, V> from ref table where offerId_start <= lookupKey with the highest offerId_start
    var refDataEntry = refOffersRange.floorEntry(lookupKey)
    // Now we need to check if offerId_end >= lookupKey
    if (lookupKeyNumber > refDataEntry.getValue().get('offerId_end')) {
       return
    }
    
    var offerName = refDataEntry.getValue().get('offerName')
    _value.put('offerName', offerName)
    return _value
 }
```

For the range strategy, stores will give a list of refRecords. You need to iterate over it and perform the operation.
This will break the backward compatibility as a range strategy is used to give single record from the store instead of list.
In case of overlapping ranges for the range Strategy, the list can contain multiple records considering the start range has the same value.

**Example**

    {"range_start": 1000, "range_end": 2000, "marketCode": "MKTN1"}
    {"range_start": 2000, "range_end": 3000, "marketCode": "MKTN2"}
    {"range_start": 3000, "range_end": 3400, "marketCode": "MKTN4"}
    {"range_start": 3000, "range_end": 4000, "marketCode": "MKTN3"}
    
    The above records will be stored in the list format based on "range_start".
    
    "1000" -> "{"recordList": [{"range_start": 1000, "range_end": 2000, "marketCode": "MKTN1"}]}"
    "2000" -> "{"recordList": [{"range_start": 2000, "range_end": 3000, "marketCode": "MKTN2"}]}"
    "3000" -> "{"recordList": [{"range_start": 3000, "range_end": 3400, "marketCode": "MKTN4"}, {"range_start": 3000, "range_end": 4000, "marketCode": "MKTN3"}]}"
    
    In the above example, two `refRecords` with "range_start": 3000 will be in one list to iterate over it.

The following **hookpoint.js** example illustrates the overlapping range strategy.

``` javascript
function defineLookup(_key, _value, _stores, _properties) {
  var lookupKey = _value.get('offerId').toString()
  var refOffers = _stores.get('refOffers')
  var refData = refOffers.floorEntry(lookupKey)
  var list=refData.getValue().get('recordList')
  for (var i = 0; i < list.length; i++) {
      var secondLookupKeyStart=list[i].get('offerId_start');
      var secondLookupKeyEnd=list[i].get('offerId_end');
      if (secondLookupKeyStart <= lookupKey && lookupKey <= secondLookupKeyEnd) {
          _value.put('offerName', list[i].get('offerName').toString())
          print('The value of enrichField is: ' + _value.get('offerName'))
          break
      }
  }
  return _value
}
```

For the `query` strategy, stores will return a stream of refRecords filtered by `enrichQuery`.
In case if `enrichQuery=*`, stores will return all refRecords. This is a Java stream and all of the stream operations are supported.

**Note:** Lambda functions are not supported.

**Example:**
```
function defineLookup(_key, _value, _stores) {
    var lookupKey = _value.get('subscriberId');
    var refData = _stores.filter(function(store) {
        var storeSubscriberId = store.get('subscriberId');
        return storeSubscriberId == lookupKey;
    }).findFirst().orElse(null);
    var refVal = refData != null ? refData.get('postcode').toString(): null;
    _value.put('status', refVal);
    return _value;
}
```

**Example headers modification:**
```
function defineLookup(_key, _value, _stores, _headers, _properties)) {
    var lookupKey = _value.get('subscriberId');
    var refData = _stores.filter(function(store) {
        var storeSubscriberId = store.get('subscriberId');
        return storeSubscriberId == lookupKey;
    }).findFirst().orElse(null);
    var refVal = refData.get('imsi')
    _headers.add('imsi', refVal.toString().getBytes())
    return _value;
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function defineLookup(_key, _value, _stores, _properties)
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for defineLookup
}
```

## Re-Processing

### onReprocess

This hookpoint will perform any transformation for the re-processed records.

| Function Name  | Input                                  | Output (Return Value) | Mandatory  | Supported Engines   |
|--------------- | -------------------------------------- | --------------------- | ---------- | ------------------- |
| `onReprocess`  | key, value in topic (Avro), Properties | Avro                  | No         | GraalVM.js, Nashorn |

**Example**

``` javascript
function onReprocess(_key, _value, _properties) {
  _value.put('v1', _value.get('v1') + 1);
  return _value;
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onReprocess(_key, _value, _properties) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for onReprocess
}
```

## Route

### onRoute

This hookpoint will perform any transformation for the route records and sends them to the topic provided.

| Function Name  | Input                                  | Output (Return Value) | Mandatory  | Supported Engines   |
|--------------- | -------------------------------------- | --------------------- | ---------- | ------------------- |
| `onRoute`      | value in topic (Avro), Properties      | Topic name            | No         | GraalVM.js, Nashorn |

**Example**

``` javascript
function onRoute(_value, _properties) {
  var status_value = _value.get('status')
  var new_status = 'NEW_ACTIVE'
  if (status_value == _properties.getProperty("status")) {
    _value.put('status', new_status)
  }    
  var topic = 'streams-hookpoint-0'
  return topic
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onRoute(_value, _properties) {         
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  //rest of the logic for onroute
}
```

## Split 

### onSplit

This hookpoint will perform any transformation for records that were split and sends them downstream. Different from other hookpoints, this hookpoint receives a [Record](https://kafka.apache.org/33/javadoc/org/apache/kafka/streams/processor/api/Record.html) and a [List](https://docs.oracle.com/javase/8/docs/api/java/util/List.html) of [Records](https://kafka.apache.org/33/javadoc/org/apache/kafka/streams/processor/api/Record.html).

| Function Name  | Input                                            | Output (Return Value)           | Mandatory  | Supported Engines   |
|--------------- | ------------------------------------------------ | ------------------------------- | ---------- | ------------------- |
| `onSplit`      | original record, list of records that were split | List of records that were split | No         | GraalVM.js, Nashorn |


**Note**: The methods `withHeaders`, `withKey`, `withTimestamp`, and `withValue` does not change the current record but creates a new one. This mean that the list will be updated with the new value.

**Examples**

1. Update a field value and headers values:

   ``` javascript
   function onSplit(_originalRecord, _splittedRecords_) {
       for each (var r in _splittedRecords) {
           var headers = r.headers();
           var key = r.key();
           headers.put("ORIGINAL_KEY", key.getBytes());

           var value = r.value();
           if (value.get("multipleUnitUsage") != null) {
               value.put("sessionId", value.get("sessionId") + "-" + value.get("multipleUnitUsage").get("ratingGroup"));
           }
       }
       return _splittedRecords;
   }
   ```

2. Update Record key.

   ``` javascript
   var ArrayList = Java.type("java.util.ArrayList");
   var LoggerFactory = Java.type('org.slf4j.LoggerFactory');
   var logger = LoggerFactory.getLogger('SplitHookpoint');
   function onSplit(_originalRecord, _splittedRecords) {
       var resultList = new ArrayList(_splittedRecords.size());
       for each (var r in _splittedRecords) {
           if (value.get("multipleUnitUsage") != null) {
               var key = r.key();
               resultList.add(r.withKey(key + "-" + value.get("multipleUnitUsage").get("ratingGroup")));
           } else {
               logger.warn("No multipleUnitSusage found! Dropping record: {}", r);
           }
       }
       return resultList;
   }
   ```

## Validation

### onValidate

This hookpoint will perform validation on the records as per the defined condition.

| Function Name  | Input                               | Output (Return Value)       | Mandatory  | Supported Engines   | 
|--------------- |-------------------------------------| --------------------------- | ---------- | ------------------- |
| `onValidate`   | Key, Value in topic (avro), Headers | Validation result (boolean) | Yes        | GraalVM.js, Nashorn | 

**Example**

``` javascript
function onValidate(_key, _value , _headers) {
    validationPredicate = _value.get('columnA') == 'A'
    return validationPredicate  //boolean value returned.
}
```

**Example with built-in functions in hookpoint**

``` javascript
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
function onValidate(_key, _value , _headers) {
          var getDate = timeManipulationBuiltIn.getDate()
          var getLocalTime = timeManipulationBuiltIn.getLocalTime()
          print("inside the re sequencing stage "+getDate)
          print("inside the re sequencing stage "+getLocalTime)
}
```

## Mapping

### onMapping

This hookpoint will perform mapping on the records as defined in the function. The schema in `config/outputSchema` is passed to the hookpoint so that you can build the mapped record. 
However, you could build and use a different schema to create the mapped record.

When this hookpoint is present, `config/configs[i]` is not be required and will not be used because the mapping process is replaced by the hookpoint. Therefore, any mapping rule will not take effect. The following properties are required for this hookpoint: 

* `config/outputSchema` - The schema defined in this property is passed to the hookpoint.
* `config/script` - The script with the hookpoint function and any other function you could define in the script.

You could still configure the error topic, categorization, and forwarding to a stage or a specific topic.

| Function Name | Input                       | Output (Return Value) | Mandatory  | Supported Engines   |
|---------------|-----------------------------|-----------------------|----------- | ------------------- |
| `onMapping`   | Input record, Output Schema | Record                | No         | GraalVM.js, Nashorn |

**Example**

``` javascript
function onMapping(_originalRecord, _outputSchema) {

    var GenericRecordBuilder = Java.type("org.apache.avro.generic.GenericRecordBuilder")
    var HashMap = Java.type("java.util.HashMap")
    var Long = Java.type("java.lang.Long")

    var person = new HashMap();
    person.put("firstName", _originalRecord.value().get("firstName"))
    person.put("lastName", _originalRecord.value().get("lastName"))

    var contactInfo = new GenericRecordBuilder(_outputSchema.getField("contactInfo").schema())
        .set("emailAddress", _originalRecord.value().get("contact").get("email"))
        .set("workPhoneNumber", _originalRecord.value().get("contact").get("phone").get("work"))
        .set("personalPhoneNumber", _originalRecord.value().get("contact").get("phone").get("personal"))
        .build();
    var address = new GenericRecordBuilder(_outputSchema.getField("address").schema())
        .set("streetName", _originalRecord.value().get("contact").get("address").get(0))
        .set("city", _originalRecord.value().get("contact").get("address").get(1))
        .build();
    var mappedRecord = new GenericRecordBuilder(_outputSchema)
        .set("person", person)
        .set("contactInfo", contactInfo)
        .set("address", address)
        .set("timestamp", Long.parseLong("1380480379123"))
        .build();

    return mappedRecord;
}

```
**Example building your own output schema**

``` javascript
function onMapping(_originalRecord, _outputSchema) {
    var SchemaParser = Java.type("org.apache.avro.Schema.Parser")
    var GenericRecordBuilder = Java.type("org.apache.avro.generic.GenericRecordBuilder")
    var stringSchema = "{\n\
       \"namespace\":\"com.avro.mapper\",\n\
       \"type\":\"record\",\n\
       \"name\":\"SomeOutputUser\",\n\
       \"fields\":[\n\
          {\n\
             \"name\":\"myFirstName\",\n\
             \"type\": \"string\"\n\
          },\n\
          {\n\
             \"name\":\"myLastName\",\n\
             \"type\": \"string\"\n\
          }\n\
       ]\n\
    }";
    var mySchema = new SchemaParser();
 
    var mappedRecord = new GenericRecordBuilder(mySchema.parse(stringSchema))
        .set("myFirstName", _originalRecord.value().get("firstName"))
        .set("myLastName", _originalRecord.value().get("lastName"))
        .build();
 
    return mappedRecord;
}
```

## Custom Properties

Custom properties are global service parameters that can be used by the hookpoint scripts, as defined in the previous sections. The parameters in the **custom.properties** file can be used to make the hookpoint scripts flexible and portable across multiple environments and systems without the need to make changes to the code.

The following example demonstrates the use of the `onCustom` hookpoint and how it can make use of the parameters defined in a **custom.properties** file. 

The script redirects all records to the topic `new-output-topic`, records that satisfy a condition—the value of the column in the record defined in the property "column" will match the value of the `condValue` property.

**onCustom hookpoint script**

``` javascript
function onCustom(_stream, _properties) {
  streams = _stream.branch(function(k,v) { return v.get(_properties.getProperty('column')) == _properties.getProperty('condValue') }, function(k,v) {return true})
      
  streams[0].to('new-output-topic')

  return streams[1]
}
```

The following values are defined in the **custom.properties** file and used by the hookpoint script for Environment A.

**custom.properties in Environment A**

``` properties
column=columnA
condValue=2222
```

The same script will work with the updated `condValue` value in Environment B.

**custom.properties in Environment B**

``` properties
column=columnA
condValue=3333
```
