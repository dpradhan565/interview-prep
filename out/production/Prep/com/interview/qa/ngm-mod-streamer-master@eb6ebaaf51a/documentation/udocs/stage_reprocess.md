# Re-processing Stage

The re-processing stage allows you to restore any non-processed message to its source topic. You must use this stage if the Streamer process cannot be done immediately. This stage will store the messages for some specified time and send them back to the source topic.

The re-processing process stage has a configurable threshold to discard the message.

## Example 1

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-output
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Reprocess
    config:
      script: /home/openet/reprocess.js
      storeName: process-store
      maxCount: 10
      interval: 5m
      recordAge: 3h
```

``` javascript
function onReprocess(_key, _value, _properties) {
  // On reprocess hookpoint we can do any
  if (_value.get('field1') == null) {
      _value.put('field1', _properties.getProperty('value'));
  }
  return _value;
}
```

## Example 2

The following section illustrates the `errorDestination` and `maxCountCategory` configuration examples. 

**Note:** The `config/errorDestination` and `config/maxCountCategory` are optional fields where categorization is performed based on the category configured.

Once the record reached below the reprocess `maxCount`, two transactions will be published:
* Input record with `_categories_count -1` in the input topic. 
* Error record with `maxCountCategory` and `_categories_count 1`. 

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-error
outputTopic: streams-input
appId: ngm_streamer_APP
topology:
  - stage: Reprocess
    config:
      storeName: process-store
      maxCount: 2
      interval: 5m
      recordAge: 3h
      errorDestination: streams-reprocess-error
      maxCountCategory: MC0001
```

**topic: streams-error** (inputTopics)

``` bash
- Original record
Headers: _categories=EC01,_categories_count=1,_processedStageID=ngmstreamersessionenrichenrichment-One
Key: NULL
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active", "eventTime": 1600218000000}

- Original record reprocess twice and reached maxCount 
Headers: _processedStageID=ngmstreamersessionenrichenrichment-One,_processing-count_ngmstreamerreprocess=,_categories=EC01,_categories_count=0
Key: NULL
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active", "eventTime": 1600218000000}
Headers: _processedStageID=ngmstreamersessionenrichenrichment-One,_processing-count_ngmstreamerreprocess=,_categories=EC01,_categories_count=0
Key: NULL
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active", "eventTime": 1600218000000}
```

**topic: streams-error** (inputTopics)

``` bash
Headers: _processing-count_ngmstreamerreprocess=,_categories=EC01,_categories_count=-1,_processedStageID=ngmstreamersessionenrichenrichment-One,ngmstreamerreprocess
Key: NULL
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active", "eventTime": 1600218000000}
```

**topic: streams-reprocess-error** (errorDestination)

``` bash
Reprocessing errorDestination topic
Headers: _processing-count_ngmstreamerreprocess=,_processedStageID=ngmstreamersessionenrichenrichment-One,ngmstreamerreprocess,_categories=MC01,EC01,_categories_count=1
Key: NULL
Value: {"subscriberId": 2001, "offerId": 1001, "is_roaming": true, "status": "Active", "eventTime": 1600218000000}
```

## Example 3

The following section illustrates an example of implementing the reprocess stage hookpoint with header invocation.

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - reprocess-input-topic
outputTopic: reprocess-result-topic
appId: streamerUniTest
topology:
  - stage: Reprocess
    config:
      storeName: process-store
      maxCount: 2
      interval: 1m
      recordAge: 1m
      errorDestination: reprocess-error-topic
      maxCountCategory: MC0001
      script: /home/openet/streamer-resources/reprocess-stage-test.js
```

To access the header during a reprocess stage using hook point, pass the `"_headers"` as shown in the following example. 
The `onReprocess` function expects the return of a record value, meaning any changes applied to the record header will not modify the record header metadata.

**Note:** For the following hook point example, the value of the processing count is retrieved from the record header and appended into a specific field in the record value.
Another operation shown by the script is to append the value from key `_categories` in the headers into a field `_message` in the record value.

**reprocess-stage-test.js**

``` javascript
function onReprocess(_key, _value, _properties, _headers) {
	var LoggerFactory = Java.type("org.slf4j.LoggerFactory");
    var LOG = LoggerFactory.getLogger("onRoute");
    var ByteBuffer = Java.type("java.nio.ByteBuffer");
    var HeaderHelper = Java.type("com.openet.odf.streamer.impl.utils.HeaderHelper");
    
    LOG.info('_headers: {}', HeaderHelper._headersToString(_headers));
    
	var status_value = _value.get('status');
	var new_status = 'UPDATED-INITIAL';
	if (status_value == 'INITIAL') {
		_value.put('status', new_status);
		_headers.add("_statusUpdated", serialize("TRUE"));
	}
	
	LOG.info("Headers contents ==========>: {}", _headers);
	var headerCount = 0;
	try{
		wrap = ByteBuffer.wrap(_headers.lastHeader("_processing-count_streamerUniTest").value());
		headerCount = wrap.getInt();
		LOG.info("headerCount is: {}", headerCount);
		if(headerCount > 0){
			var currentStat = _value.get("status");
			_value.put("status", currentStat + "_reprocess_" + headerCount);
		}
	}
	catch(e){
		LOG.warn("Got problem here: ", e);
		//do nothing
	}
	
	var byteArrayCat = _headers.lastHeader("_categories").value();
	var _categories = deserialize(byteArrayCat);
	if(_categories != null){
		var _message = _value.get("_message");
		LOG.info("_message: {}.", _message);
		if(_message != null){
			if(!String(_message).contains(_categories)){
				_value.put("_message", _message + "," + _categories);
			}
		}
		else{
			_value.put("_message", _categories);
		}
	} 
	
	return _value;
}
```

## Configuring Forwarding to a Stage or to a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:
* sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or
* sending the records to a specific stage downstream and skip the stages in between.

`successDestination` is the topic or the stage that the records will be forwarded after the logic for this stage is completed.
`errorDestination` is the topic or the stage to forward the error records.

The syntax for forwarding to a stage is `$s_` followed by the alias of the stage that the records will be forwarded to.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Reprocess
    config:
      storeName: reprocess-state-store
      maxCount: 2
      interval: 30s
      recordAge: 1m
      successDestination: $s_route.2
      errorDestination: $s_reprocess.2
    alias: reprocess.1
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
        - predicate: status=="Active"
          destination: streams-route-2
      successDestination: route-destination-output
      defaultDestination: streams-route-default-2
      errorTopic: streams-route-error-2
      mode: RELAY
    alias: route.2
  - stage: Reprocess
    config:
      storeName: reprocess-state-store-two
      maxCount: 2
      interval: 30s
      recordAge: 1m
      successDestination: reprocess-output
      errorDestination: reprocess-error
    alias: reprocess.2
```

In this example,
* the records that are successfully processed by `reprocess.1` stage will be sent directly to `route.2` stage, `route.1` will be skipped.
* the error records, records that have achieved the maximum reprocessing count will be sent directly to `reprocess.2` stage, `route.1` and `route.2` will be skipped.
* the records that are successfully processed by `reprocess.2` stage will be sent directly to the reprocess-output topic.
* the error records will be sent directly to the reprocess-error topic.
* `errorDestination` takes precedence over `errorTopic`. If both are configured, `errorTopic` is ignored.
