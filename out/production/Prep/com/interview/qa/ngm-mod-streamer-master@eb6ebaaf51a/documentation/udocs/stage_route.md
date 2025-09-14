# Route Stage

The route stage allows you to route the records to a specific topic. 

In the following example, records that match the first predicate with `status=="DISCONNECTED"` are routed to the first destination, `streams-route-0`. 

As for records that match the second predicate with `status=="ACTIVE"`, they are routed to the second destination, `streams-route-1`. Records that do not match the first and second predicates are routed to the defaultDestination, `streams-default-route-0`.

All records are not forwarded to the downstream processors when the mode is set to "ROUTE". When the predicate evaluation fails, the error records are routed to the errorTopic, `streams-error`.

**Note:** If a script is specified, the `routePredicate` is ignored.

## Example with routePredicate

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Route
      config:
        descriptors:
          - predicate: status=="DISCONNECTED"
            destination: streams-route-0
          - predicate: status=="ACTIVE"
            destination: streams-route-1
        defaultDestination: streams-default-route-0
        errorTopic: streams-error
        mode: ROUTE
```

In the following example, the **route-sample.js** script provided contains the onRoute hookpoint.
The onRoute hookpoint modifies the records with `status=="ACTIVE"` to `status=="NEW_ACTIVE"` and routes it to the `streams-hookpoint-0` topic. 

All records are forwarded to the downstream processors when the mode is set to "RELAY".
When the script execution fails, the error records are routed to the errorTopic, `streams-error`.

## Example with Script

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Route
    config:
      script: /home/openet/route-sample.js
      defaultDestination: streams-default-route-0
      errorTopic: streams-error
      mode: RELAY
```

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

## Example using a Header in Predicate

In the following example, routing is determined by the contents or some condition in the record header. The route stage can process predicate which involves a record header.

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Route
      config:
        descriptors:
           - predicate: f1==6 && status == $h_status
	          destination: t3
	        - predicate: f1==5 && Number($h_defaultNumber) == 10
	          destination: t3
	        - predicate: f1==2 && $h__categories.contains('TH02')
	          destination: t2
	        - predicate: $h__categories.contains('TH01')
	          destination: t1
        defaultDestination: streams-default-route-0
        errorTopic: streams-error
        mode: ROUTE
```

**Record header example**
```
RecordHeader("_categories": "T0,T1,T2,T3,TE,TH01,TH02")
RecordHeader("defaultNumber": "10")
RecordHeader("status": "INITIAL")
```

From the above example, take note of the following:
* `Number($h_defaultNumber)`—takes the latest value of `defaultNumber` in the record header and parse it as number so that it can be evaluated against an Integer.
* `$h__categories.contains('TH02')`—check if the latest value of `_categories` in the record header has the String 'TH02'.

## Example using a Header in Hookpoint Script

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Route
    config:
      script: /home/openet/route-stage-test.js
      defaultDestination: streams-default-route-0
      errorTopic: streams-error
      mode: RELAY
```

``` javascript
function onRoute(_value, _headers) {
	var LoggerFactory = Java.type("org.slf4j.LoggerFactory");
    var LOG = LoggerFactory.getLogger("onRoute");
    
    LOG.info('_headers: {}', _headers);
    
    var byteArrayCat = _headers.lastHeader("_categories").value();
    
    var _categories = deserialize(byteArrayCat)
    LOG.info('_categories: {}', _categories);
    
	var status_value = _value.get('status');
	var new_status = 'UPDATED-INITIAL';
	if (status_value == 'INITIAL') {
		_value.put('status', new_status);
	}
	
	var topic = "t0";
	if(_categories != null &&  _categories.contains("TH01")){
		topic = 'hookpoint-0';
	}
	
	var arrCategories = deserialize(byteArrayCat).split(",")
    if(arrCategories.length == 3 && arrCategories[2] == 'CH004')
    {
		topic = "hookpoint-1"
	}
	
	return topic;
}

function deserialize(byteArray){
	var serdes = Java.type("com.openet.odf.streamer.impl.serdes.RecordHeaderSerdes")
	
	if(byteArray != null){
		return serdes.deserialize(byteArray);
	}
	
	return null;
}
```

**Record header example**
```
RecordHeader("_categories": "T0,T1,T2,T3,TE,TH01,TH02")
RecordHeader("defaultNumber": "10")
```

From the above example, take note of the following:
* `_headers` is accessible in the route stage hookpoint.

## Example using a Header in Hookpoint Script by Accessing Reprocessing Count

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Route
    config:
      script: /home/openet/route-stage-test.js
      defaultDestination: streams-default-route-0
      errorTopic: streams-error
      mode: RELAY
```

``` javascript
function onRoute(_value, _headers) {
	var LoggerFactory = Java.type("org.slf4j.LoggerFactory");
    var LOG = LoggerFactory.getLogger("onRoute");
    
    LOG.info('_headers: {}', _headers);
    
    var byteReprocessingCount = _headers.lastHeader("_processing-count").value();
    
    var _processing-count = convertByteArrayToInteger(byteReprocessingCount);
    LOG.info('byteReprocessingCount: {}', byteReprocessingCount);
    
	var topic = "t0";
	if(_processing-count > 1){
		topic = 'hookpoint-1';
	}
	
	return topic;
}

function convertByteArrayToInteger(data) {
	return ((data[0] & 0xFF) << 24) |
	        ((data[1] & 0xFF) << 16) |
	        ((data[2] & 0xFF) << 8) |
	        ((data[3] & 0xFF) << 0);
}
```

**Record header example**
```
RecordHeader("_processing-count": b'\x00\x00\x00\x03')
```

From the above example, take note of the following:
* `_headers` is accessible in the route stage hookpoint.
* `_processing-count` is stored as a hex-based binary and requires the function, `convertByteArrayToInteger` to convert to an Integer object.

## Example with routePredicate and Categorization
The following section illustrates the routing stage with routing predicates along with `config/descriptors[i]/category`, `defaultDestinationCategory`,  and `errorCategory` configuration examples.

When the predicate tests 'true', the respective categories when configured is added to the record with `_categories` header together with `_categories_count` header set to value "1". If a record is routed to `defaultDestination`, then `defaultDestinationCategory` (if configured) is added to the record header. 
Similarly, if a predicate evaluation fails and the record is routed to `errorTopic`, then `errorCategory` (if configured) is headed to the header as mentioned above.

**Note:** `config/descriptors[i]/category`, `defaultDestinationCategory`, and `errorCategory` are optional fields where categorization is performed based on the category configured.

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Route
    config:
      descriptors:
        - predicate: status=="DISCONNECTED"
          destination: streams-route-1-0
          category: RC01
        - predicate: subscriberId=="10000"
          destination: streams-route-2-0
          category: RC02
      errorTopic: streams-error
      errorCategory: EC01
      defaultDestination: streams-default-route-0-0
      defaultDestinationCategory: RC00
      mode: RELAY
```

**topic: streams-input** (inputTopic)
``` bash
Headers: _origin=test_data_18_03.csv,_origin-type=sftpfilestreamsource
Key: {"schema":{"type":"struct","fields":[{"type":"int64","optional":true,"default":1578300645,"field":"subscriberId"}],"optional":true,"name":"cactiveom.example.cdr.RoKey"},"payload":{"subscriberId":10000}}
Value: {"subscriberId": {"long": 10000}, "offerId": {"long": 200000001}, "status": {"string": "ACTIVE"}, "active": {"string": "YES"}, "date": {"string": "2022/07/16"}, "offerName": {"string": "OFFER_1"}, "is_roaming": {"string": "true"}, "_line": {"string": "10000,200000001,true,ACTIVE,OFFER_1,100.00,YES,2022/07/16"}, "_error": null}
Headers: _origin=test_data_18_03.csv,_origin-type=sftpfilestreamsource
Key: {"schema":{"type":"struct","fields":[{"type":"int64","optional":true,"default":1578300645,"field":"subscriberId"}],"optional":true,"name":"cactiveom.example.cdr.RoKey"},"payload":{"subscriberId":10002}}
Value: {"subscriberId": {"long": 10002}, "offerId": {"long": 200000005}, "status": {"string": "ACTIVE"}, "active": {"string": "YES"}, "date": {"string": "2022/07:16"}, "offerName": {"string": "OFFER_1"}, "is_roaming": {"string": "true"}, "_line": {"string": "10002,200000005,true,ACTIVE,OFFER_1,100.00,YES,2022/07:16"}, "_error": null}
Headers: _origin=test_data_18_03.csv,_origin-type=sftpfilestreamsource
Key: {"schema":{"type":"struct","fields":[{"type":"int64","optional":true,"default":1578300645,"field":"subscriberId"}],"optional":true,"name":"cactiveom.example.cdr.RoKey"},"payload":{"subscriberId":10001}}
Value: {"subscriberId": {"long": 10001}, "offerId": {"long": 200000004}, "status": {"string": "DISCONNECTED"}, "active": {"string": "NO"}, "date": {"string": "2022-07/27"}, "offerName": {"string": "OFFER_2"}, "is_roaming": {"string": "true"}, "_line": {"string": "10001,200000004,true,DISCONNECTED,OFFER_2,120.00,NO,2022-07/27"}, "_error": null}
```

**topic: streams-route-1-0**
```bash
Headers: _origin=test_data_18_03.csv,_origin-type=sftpfilestreamsource,_categories=RC01,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int64","optional":true,"default":1578300645,"field":"subscriberId"}],"optional":true,"name":"cactiveom.example.cdr.RoKey"},"payload":{"subscriberId":10001}}
Value: {"subscriberId": {"long": 10001}, "offerId": {"long": 200000004}, "status": {"string": "DISCONNECTED"}, "active": {"string": "NO"}, "date": {"string": "2022-07/27"}, "offerName": {"string": "OFFER_2"}, "is_roaming": {"string": "true"}, "_line": {"string": "10001,200000004,true,DISCONNECTED,OFFER_2,120.00,NO,2022-07/27"}, "_error": null}
```

**topic: streams-route-2-0**
```bash
Headers: _origin=test_data_18_03.csv,_origin-type=sftpfilestreamsource,_categories=RC02,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int64","optional":true,"default":1578300645,"field":"subscriberId"}],"optional":true,"name":"cactiveom.example.cdr.RoKey"},"payload":{"subscriberId":10000}}
Value: {"subscriberId": {"long": 10000}, "offerId": {"long": 200000001}, "status": {"string": "ACTIVE"}, "active": {"string": "YES"}, "date": {"string": "2022/07/16"}, "offerName": {"string": "OFFER_1"}, "is_roaming": {"string": "true"}, "_line": {"string": "10000,200000001,true,ACTIVE,OFFER_1,100.00,YES,2022/07/16"}, "_error": null}
```

**topic: streams-default-route-0-0**
```bash
Headers: _origin=test_data_18_03.csv,_origin-type=sftpfilestreamsource,_categories=RC00,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int64","optional":true,"default":1578300645,"field":"subscriberId"}],"optional":true,"name":"cactiveom.example.cdr.RoKey"},"payload":{"subscriberId":10002}}
Value: {"subscriberId": {"long": 10002}, "offerId": {"long": 200000005}, "status": {"string": "ACTIVE"}, "active": {"string": "YES"}, "date": {"string": "2022/07:16"}, "offerName": {"string": "OFFER_1"}, "is_roaming": {"string": "true"}, "_line": {"string": "10002,200000005,true,ACTIVE,OFFER_1,100.00,YES,2022/07:16"}, "_error": null}
```

## Configuring Forwarding to a Stage or to a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:
* sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or
* sending the records to a specific stage downstream and skip the stages in between.

`successDestination` specifies the topic or stage that the records will be forwarded after the logic for this stage is completed. It must be used with RELAY mode:
* RELAY without successDestination: Records are forwarded downstream.
* RELAY with successDestination: Records are forwarded to successDestination. If it is a stage, the records will continue downstream. If it is a topic, the records are sent only to that topic.

`errorDestination` specifies the topic or stage to forward the error records.

`config/descriptors[i]/destination` and `config/defaultDestination` have been changed to accept a stage alias as well as a topic.

To forward to a stage, use the `$s_` syntax followed by the stage alias. Example:

```
 successDestination: output-topic - Records go directly to this topic, skipping downstream stages.
 errorDestination: $s_enrich - Records go to the downstream stage with alias "enrich," skipping stages in between.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Route
    config:
      descriptors:
        - predicate: country=="canada"
          destination: streams-route
      defaultDestination: streams-route-default
      successDestination: $s_route.2
      errorDestination: $s_route.3
      errorTopic: streams-route-error
      mode: RELAY
    alias: route.1
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      selectKeys: country
      storeName: streams-aggregate-store-2
      errorTopic: streams-error
      timeWindow: 2m
    alias: aggregation.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="ireland"
          destination: streams-route-2
      defaultDestination: streams-route-default-2
      successDestination: streams-route-topic
      errorDestination: streams-route-error-2
      mode: RELAY
    alias: route.2
  - stage: Route
    config:
      descriptors:
        - predicate: country=="unitedstates"
          destination: streams-route-3
      defaultDestination: streams-route-default-3
      successDestination: streams-route-topic
      errorDestination: streams-route-error-3
      mode: RELAY
    alias: route.3
```

In this example,
* the records that are successfully processed by `route.1` stage will be sent to the `config/descriptors[i]/destination`: streams-route and because the mode is 'RELAY', they will be forwarded to `successDestination` and directly to `route.2` stage, `aggregation.1` will be skipped.
* the error records will be sent directly to `route.3` stage, `aggregation.1` and `route.2` will be skipped.
* the records that are successfully processed by `route.2` stage will be sent to the `config/descriptors[i]/destination`: streams-route-2 topic, and because the mode is 'RELAY', they will be forwarded to `successDestination` which is streams-route-topic.
* the error records from `route.2` stage will be sent directly to the streams-route-error-2 topic.
* `errorDestination` takes precedence over `errorTopic`. If both are configured, the `errorTopic` is ignored.

```yaml
topology:
  - stage: Route
    config:
      descriptors:
        - predicate: country=="canada"
          destination: $s_route.2
      defaultDestination: $s_route.3
      errorTopic: streams-route-error
      mode: ROUTE
    alias: route.1
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      selectKeys: country
      storeName: streams-aggregate-store-2
      errorTopic: streams-error
      timeWindow: 2m
    alias: aggregation.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="ireland"
          destination: streams-route-2
      defaultDestination: streams-route-default-2
      mode: ROUTE
    alias: route.2
  - stage: Route
    config:
      descriptors:
        - predicate: country=="unitedstates"
          destination: streams-route-3
      defaultDestination: streams-route-default-3
      mode: ROUTE
    alias: route.3
```

In this example,
* in `route.1`, the records where the `config/descriptors[i]/predicate` is evaluated to 'true' will be sent directly to `config/descriptors[i]/destination`, `route.2 stage` and `aggregation.1` stage will be skipped. 
* the records where the predicate is evaluated to 'false' will be sent to `config/defaultDestination` directly to `route.3` stage, `aggregation.1` and `route.2` will be skipped.
* in `route.2`, the records where the `config/descriptors[i]/predicate` is evaluated to 'true' will be sent directly to `config/descriptors[i]/destination`, streams-route-2 topic.
* the records where the predicate is evaluated to 'false' will be sent to `config/defaultDestination` directly to streams-route-default-2 topic.
* in `route.3`, the records where the `config/descriptors[i]/predicate` is evaluated to 'true' will be sent directly to `config/descriptors[i]/destination`, streams-route-3 topic.
* the records where the predicate is evaluated to 'false' will be sent to `config/defaultDestination` directly to streams-route-default-3 topic.

## Route Predicate with Regular Expression

Predicate supports the use of regular expression to validate fields. The following syntax is used for the regular expression in predicate.
* ```predicate: new RegExp(regex_expression).test(field_or_literal_to_match_against_the_regex)```

For example:
* ```predicate: new RegExp("DISCONNECTED").test(status) && status != "DISCONNECTED1"```
* ```predicate: new RegExp([1]{4}0).test(v3.A1_2.B2_1.D2_1)```

**Note** : The "." dots are not considered as literal when there is a value preceded by a dot. For example, ```predicate: "2.0+1+3"``` will be translated as "2.get(0)+1+3:." The dot example is treated as an inner field.

For the predicate that contains ```predicate: new RegExp("[0-9]{1,3}\.[0-9]{1,3}").test(field-name)```, where there is "\[" a bracket or some other special characters after the dot, it is not treated as an inner field but is considered as a dot.

For an example configuration, see [Predicate with Regular Expression](#predicate-with-regular-expression).

### Predicate with Regular Expression

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
appId: ngmstreamerroute
inputTopics: 
  - streams-input-4
outputTopic: streams-output-4
stateDir: /tmp/kafka-streams
topology:
  - stage: Route
    config:
      descriptors:
        - predicate: new RegExp([1]{4}0).test(v3.A1_2.B2_1.D2_1)
          destination: streams-route-4-0
        - predicate: v3.A1_2.B1_1.C1_1==110 || v3.A1_2.B1_1.C1_1==440
          destination: streams-route-4-1
      defaultDestination: streams-default-route-4-0
      errorTopic: streams-error-4
      mode: ROUTE

```

### Route Stage Built-in Functions for Predicate Attribute

Built-in functions provide you with the ability to evaluate your custom expression in the route predicate attribute.
A built-in function is provided in the product and can be referenced with `$f_functionName`.
Built-in functions that can be used for route predicate: [functions with description](./stage_mapping_functions.md#available-built-in-functions).
The field will hold a single value and does not reference other data structures.

Route predicates supports the usage of multiple functions in the same predicate but the result must always be of Boolean type.

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
appId: ngmstreamerroute
inputTopics: 
  - streams-input-4
outputTopic: streams-output-4
stateDir: /tmp/kafka-streams
topology:
  - stage: Route
    config:
      descriptors:
        - predicate: v1==1 && $f_cutPrefix('a1',f1)=="VoLTE"
          destination: streams-route-1-0
        - predicate: $f_strEq(f1,'MMS') && $f_strCat(f3,'0','3','5') == "b3035" && v1 ==2
          destination: streams-route-2-0
        - predicate: v1==3 && $f_isAlpha(f2) && $f_isAlpha(f1) && $f_isAlpha(f2) && $f_isAlpha(f3)
          destination: streams-route-3-0
      defaultDestination: streams-default-route-1-0
      errorTopic: streams-error-1
      mode: ROUTE

```