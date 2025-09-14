# Query Strategy in Enrichment Stage

The query strategy type is used to perform complex queries for large reference dataset. 

It supports Change Data Capture (CDC) with high load. To achieve better performance, specific indexes can be added on particular fields from the ref table.  

## Query Strategy Configuration

The `query` strategy includes two configuration parameters: `enrichQuery` and `refIndexes`.

The `enrichQuery` parameter contains a query in the CQEngine format to retrieve one or multiple records from the reference dataset.

Apart from CQEngine functions, the built-in functions can be used to create complex queries.

Within the `enrichQuery` and `refIndexes` parameters, the following additional substitutions can be used:
* `$v_fieldName`—replaced with the value of `fieldName` field from the input record.
* `$h_headerName`—replaced with the value of `headerName` header from the input record.

If you have the `enrichFields` parameter, it is expected that the `enrichQuery` parameter will return only one result.
If you use the `script` parameter, the `enrichQuery` parameter can return any number of the results.

The `refIndexes` parameter defines a comma-separated list of fields that can be queried where the index type for each field (optional) is used for better performance and is an optional transformation for the field.
When transformation is set, the transformed value is used in the query (not the original field value). But enrichment is done with the original value and not with transformed value.

It is possible to add multiple indexes on the same attribute. In this case, the field names and transformations can be the same (for example, `offerId:NavigableIndex:$f_toUpper(offerId),offerId:HashIndex:$f_toUpper(offerId)`).

The following are valid `refIndexes`:
* offerId
* offerId:HashIndex
* offerId:NavigableIndex:$f_toUpper(offerId),offerId:HashIndex:$f_toUpper(offerId)
* offerName:NavigableIndex:$f_strLen(offerName)
* offerId:NavigableIndex,offerId:HashIndex

The following is an invalid `refIndexes`:
* offerId:NavigableIndex:$f_toUpper(offerId),offerId:HashIndex:$f_strSub(offerId,0,2)—different transformations for the same field.

The `enrichFields` parameter cannot contain a `key` as the first argument, but rather a ref table name. 
* A correct example—`enrichFields: refOffers:offerName:offerName`.
* An incorrect example—`enrichFields: offerId:refOffers:offerName:offerName`.

`refTableKey` defines the name of the field that is used as a primary key of the reference dataset records.
If this parameter is not set (as it is an optional parameter)—the primary key is taken from the key of the record in the reference data topic.
It is possible to insert, update, and remove records from the reference dataset. To remove a record, you must pass the value as `null`.

## Limitations

* Multiple strategies are not supported with `query` strategy.
* Only one reference table is supported.
* Only one attribute can be built for a particular field. This means that in `refIndexes`, each field can be mentioned only once.
* When `refTableKey` is set, it is not possible to remove the records from the reference dataset as the primary key is taken from the value itself.
* The reference table structure changes are not supported (adding or removing fields to the table).
* If `enrichQuery` returns more than one result and `enrichFields` is configured, the input record will not be enriched and will be sent to the `error` topic.

## Supported Functions

The following table lists the predefined functions that can be used directly in the `enrichQuery` parameter.

| Name                  | Examples                                             
|-----------------------|------------------------------------------------------
| equal                 | equal("offerId", 1001), equal("offerId", $v_offerId) 
| in                    | in("offerId", 1001, 1002, 1003)                      
| lessThan              | lessThan("offerId", 2000)                            
| greaterThan           | greaterThan("offerId", 1000)                         
| between               | between("offerId", 1000, 2000)                       
| startsWith            | startsWith("offerName", "Data1")                     
| endsWith              | endsWith("offerName", "20GB")                        
| contains              | contains("offerName", "20")                          
| isContainedIn         | isContainedIn("offerName", "Offer is Data10GB.")     
| matchesRegex          | matchesRegex("offerName", "Data.\*")                 
| has (aka IS NOT NULL) | has("offerName")                                     
| longestPrefix         | longestPrefix("offerName", "Data")                   

There is also a list of functions that can be used in the `enrichQuery` and `refIndexes` parameters.

These functions are listed in [Mapping Functions](stage_mapping_functions.md) and [Mapping Time Manipulation Functions](stage_mapping_time_manipulation_functions.md).

To call a built-in function, the following syntax must be used:

* `$f_functionName(param1, param2)`

For example, `$f_datetime2Epochseconds(eventTimeString, 'yyyy-MM-dd HH:mm:ss[Z]')`

## Supported Index Types

If no index is specified for the field, `FallbackIndex` is used. This index has the lowest performance as it will only go through all the records one-by-one.

Currently, the following indexes are supported:
* HashIndex—can be used for queries of type `equal` and `in`.
* NavigableIndex—can be used for queries of type `equal`, `in`, `lessThan`, `greaterThan`, and `between`.
* UniqueIndex—can be more efficient than `HashIndex` when used with (and only with) attributes that uniquely identify objects (primary key-type attributes). Can be used for queries of type `equal` and `in`.
* RadixTreeIndex—can be used for queries of type `equal`, `in`, and `startsWith`.
* ReversedRadixTreeIndex—can be used for queries of type `equal`, `in`, and `endsWith`.
* InvertedRadixTreeIndex—can be used for queries of type `equal`, `in`, `isContainedIn`, and `longestPrefix`.
* SuffixTreeIndex—can be used for queries of type `equal`, `in`, `endsWith`, and `contains`.

## Examples

### Reference Data Offers

**topic: streams-ref-offers**

``` bash
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-ref-offers --property value.schema="`cat etc/offer.avsc`"
{"offerId":"1001","offerName":"Data1GB","entitlement":10000,"renewalDate":"2020-11-01 10:00:00+0200","eventTime":1582838760}
{"offerId":"1002","offerName":"Data2GB","entitlement":20000,"renewalDate":"2020-11-02 10:00:00+0200","eventTime":1582838760}
{"offerId":"1001","offerName":"Data3GB","entitlement":10000,"renewalDate":"2020-11-03 10:00:00+0200","eventTime":1582838760}
{"offerId":"1001","offerName":"Data10GB","entitlement":10000,"renewalDate":"2020-11-05 10:00:00+0200","eventTime":1604511792}  eventTime = 2020-11-04 19:43:12+0200
{"offerId":"1002","offerName":"Data20GB","entitlement":20000,"renewalDate":"2020-11-04 10:00:00+0200","eventTime":1604400192}  eventTime = 2020-11-03 12:43:12+0200
```

### Example 1—equal - analog of key strategy

The following example makes a full comparison of the `offerId` field values from the reference dataset and input record.

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      refIndexes: offerId
      enrichQuery: equal("offerId", $v_offerId)
      enrichFields: refOffers:offerName:offerName
      errorTopic: streams-error
      enrichStrategy: query
```

| Examples                                                                                                                                                                                                                                                                                                                                                                                         
|---------------------------------------------------------------------------------------------------------------------------------
| **input record:**
| {"offerId":"1001","eventTime":1582838760000}
| **result query:**
| equal("offerId", "1001")
| **found reference data record:**
| {"offerId":"1001","offerName":"Data10GB","entitlement":10000,"renewalDate":"2020-11-05 10:00:00+0200","eventTime":1604511792} 
| **Enriched record:**
| {"offerId":"1001","eventTime":1582838760000, "offerName": "Data10GB"} 
|
| **input record:**
| {"offerId":"1002","eventTime":1582838760000}
| **result query:**
| equal("offerId", "1002")
| **found reference data record:**
| {"offerId":"1002","offerName":"Data20GB","entitlement":20000,"renewalDate":"2020-11-04 10:00:00+0200","eventTime":1604400192}
| **Enriched record:**
| {"offerId":"1002","eventTime":1582838760000, "offerName": "Data20GB"} 

### Example 2—contains, strSub

The following example will firstly create the index on a transformed (with `strSub` method) value of the `offerName` field. 

Example, for `offerName = Data10GB` in `enrichQuery`, you have '10' as the value for the `offerName` ref data field.
Check if this transformed String contains the substring of `offerId` from the input record.

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      refIndexes: offerName:HashIndex:$f_strSub(offerName, 4, 6)
      enrichQuery: contains("offerName", $f_strSub($v_offerId, 3, 4))
      enrichFields: refOffers:offerName:offerName
      errorTopic: streams-error
      enrichStrategy: query
```

| Examples                                                                                                                                                                                                                                                                                                                                                                                           
|----------------------------------------------------------------------------------------------------------------------------------
| **input record:**
| {"offerId":1001,"eventTime":1582838760000}
| **result query:**
| contains("offerName", "1")
| **found reference data record:**
| {"offerId":"1001","offerName":"Data10GB","entitlement":10000,"renewalDate":"2020-11-05 10:00:00+0200","eventTime":1604511792}
| **Enriched record:**
| {"offerId":"1001","eventTime":1582838760000, "offerName": "Data10GB"}
|
| **input record:**
| {"offerId":1002,"eventTime":1582838760000}
| **result query:**
| contains("offerName", "2")
| **found reference data record:**
| {"offerId":"1002","offerName":"Data20GB","entitlement":20000,"renewalDate":"2020-11-04 10:00:00+0200","eventTime":1604400192}
| **Enriched record:**
| {"offerId":"1002","eventTime":1582838760000, "offerName": "Data20GB"} 

### Example 3—datetime2Epochseconds, greaterThan, lessThan

The following example transforms the reference data, `renewalDate` field value from date String to epoch seconds providing custom format pattern.
If the pattern is not provided, the default one is taken — `yyMMdd[HHmmssS[Z]]`. In this case, a call to the function looks like this: `$f_datetime2Epochseconds(renewalDate)`.

The same transformation is used in `enrichQuery` for input record `eventTimeStart` field.
After that, compare the epoch seconds using `lessThan` and `greaterThan` methods.

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      refIndexes: renewalDate:NavigableIndex:$f_datetime2Epochseconds(renewalDate, 'yyyy-MM-dd HH:mm:ss[Z]')
      enrichQuery: and ( greaterThan("eventTime", $f_datetime2Epochseconds($v_eventTimeStart, "yyyy-MM-dd HH:mm:ssZZZZZ")), lessThan("renewalDate", $v_eventTimeEnd) )
      enrichFields: refOffers:offerName:offerName
      errorTopic: streams-error
      enrichStrategy: query
```

| Examples                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       
|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
| **input record:**
| {"offerId":"1001","eventTimeStart":"2020-11-04 10:00:00+0200","eventTimeEnd":"2020-11-07 10:00:00+0200"}
| **result query:**
| and ( greaterThan("eventTime", 1604476800), lessThan("renewalDate", 1604736000) )
| **found reference data record:**
| {"offerId":"1001","offerName":"Data10GB","entitlement":10000,"renewalDate":"2020-11-05 10:00:00+0200","eventTime":2020-11-04 19:43:12+0200}
| **Enriched record:**
| {"offerId":"1001","eventTimeStart":"2020-11-04 10:00:00+0200","eventTimeEnd":"2020-11-07 10:00:00+0200", "offerName": "Data10GB"} 
|
| **input record:**
| {"offerId":"1002","eventTimeStart":"2020-11-02 10:00:00+0200","eventTimeEnd":"2020-11-04 12:00:00+0200"}
| **result query:**
| and ( greaterThan("eventTime", 1604304000), lessThan("renewalDate", 1604484000) )
| **found reference data record:**
| {"offerId":"1002","offerName":"Data20GB","entitlement":20000,"renewalDate":"2020-11-04 10:00:00+0200","eventTime":2020-11-03 12:43:12+0200}
| **Enriched record:**
| {"offerId":"1002","eventTimeStart":"2020-11-02 10:00:00+0200","eventTimeEnd":"2020-11-04 12:00:00+0200", "offerName": "Data20GB"} 


### Example 4—script

In this example, use the `javascript` script to enrich the input record.

This script contains the `defineLookup` function. This function can take three or four parameters:
* `_key`—key of the input record.
* `_value`—value of the input record.
* `_stores`—Java stream of the records, returned from the reference dataset based on `enrichQuery` (to get all records configure `enrichQuery: *`).
   
   **Note:** All Java stream operations are supported. Lambda syntax is not supported.
* `_headers`—headers of the input record (this parameter is optional).

**streamer.yaml config:**

``` yaml
topology:
  - stage: Enrichment
    config:
      script: /home/openet/streamer-resources/hookpoint.js
      refTableName: refOffers
      refTableTopic: streams-ref-offers
      refTableKey: offerId
      enrichSchema: schemas/enrich.avsc
      refIndexes: offerId
      enrichQuery: *
      errorTopic: streams-error
      enrichStrategy: query
```

Content of the `hookpoint.js` file:

```javascript
function defineLookup(_key, _value, _stores) {
    var lookupKey = _value.get('offerId');
    var refData = _stores.filter(function(refDataRecord) {
        var offerId = refDataRecord.get('offerId');
        return offerId == lookupKey;
    }).findFirst().orElse(null);
    var refVal = refData != null ? refData.get('offerName').toString(): null;
    _value.put('offerName', refVal);
    return _value;
}
```

With this configuration, you can retrieve all of the records from the reference dataset. It is not recommended with huge datasets.
Enrichment can be done in `defineLookup` directly and the `_value` must be returned.
To send input record to the `error` topic without enrichment, return `null` from `defineLookup` method.
