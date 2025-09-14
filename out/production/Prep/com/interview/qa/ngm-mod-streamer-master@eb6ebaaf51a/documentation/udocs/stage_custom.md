# Custom Stage

The custom stage allows you to perform any transformation for both stateless and stateful on the stream that is not covered by existing stages. 
This is achieved by using the `onCustom` hookpoint.

## Routing Examples

**streamer.yaml**
``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
  - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
  - stage: Custom
    config:
      script: /home/openet/route.js
```

**route.js**

The following example shows how to redirect a record into different topics using `onCustom`.

``` javascript
function onCustom(_stream, _properties) {
  // split stream according to field values and route to respective topic 
  // https://kafka.apache.org/23/javadoc/org/apache/kafka/streams/kstream/KStream.html#branch-org.apache.kafka.streams.kstream.Predicate...-
  streams = _stream.branch(function(k,v) { return v.get('f1') == "B" }, function(k,v) { return v.get('f1') == "C" }, function(k,v) {return true})
  // first stream (with condition f1=="B") will write into topic call 'streams-B'
  streams[0].to('streams-B')
  // second stream (with condition f1=="C") will write into topic call 'streams-C'
  streams[1].to('streams-C')
  // third stream contains records which does not meet the previous conditions
  // return third stream back to streamer (continue processing) and finally write into output topic defined in streamer config
  return streams[2]
}
```

The following example shows how to manipulate a record into multiple records out from the Streamer using `onCustom`.

``` javascript
function onCustom(_stream, _properties) {
  var SchemaBuilder = Java.type("org.apache.avro.SchemaBuilder")
  var GenericRecordBuilder = Java.type("org.apache.avro.generic.GenericRecordBuilder")
  var ValueMapper = Java.type("org.apache.kafka.streams.kstream.ValueMapper")
  var Arrays = Java.type("java.util.Arrays")

  var myValueMapper = new ValueMapper(
    function(v) {
      var schema1 = SchemaBuilder
        .record("DevTest").namespace("com.openet.odf")
        .fields()
        .name("f1").type().stringType().noDefault()
        .name("f2").type().intType().noDefault()
        .name("f3").type().stringType().noDefault()
        .name("f4").type().optional().stringType()
        .endRecord();
      var value1 = new GenericRecordBuilder(schema1)
        .set("f1", v.get("f1"))
        .set("f2", v.get("v3"))
        .set("f3", "c")
        .set("f4", "d")
        .build();
      var value2 = new GenericRecordBuilder(schema1)
        .set("f1", v.get("f1"))
        .set("f2", v.get("v3"))
        .set("f3", "cc")
        .set("f4", "dd")
        .build();
      return Arrays.asList(value1,value2);
    }
  )
  streams = _stream.flatMapValues(myValueMapper)
  return streams
}
```

## Configuring Forwarding to a Stage or to a Specific topic

The `config/successDestination` configuration property was introduced to support:
* sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or
* sending the records to a specific stage downstream and skip the stages in between.

`successDestination` is the topic or the stage that the records will be forwarded after the logic for this stage is completed.
`errorDestination` is not supported in the custom stage because there is no error handling logic implemented in this stage.

The syntax for forwarding to a stage is `$s_` followed by the `alias` of the stage that the records will be forwarded to.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 successDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Custom
    config:
      script: /home/openet/custom.js
      successDestination: $s_aggregation.1
    alias: custom.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="ireland"
          destination: streams-route
      defaultDestination: streams-route-default
      errorTopic: streams-route-error
      mode: ROUTE
    alias: route.1
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      storeName: streams-aggregate-store-2
      errorTopic: streams-error
      timeWindow: 24h
    alias: aggregation.1
```

In this example, the records that are successfully processed by `custom.1` stage will be sent directly to `aggregation.1 stage`, `route.1` will be skipped.

## _topic example

The `addTopicNameHeader` configuration can be used to add the input topic name to the value of the `_topic` header of a record before sending them to downstream stages.
The following example illustrates how to access the `$h__topic` value using `onCustom`.

**streamer.yaml**
``` yaml
bootstrapServers: odf-cluster-kafka-bootstrap:9092
schemaRegistryUrl: http://odf-cluster-schema-registry:8081
inputTopics:
- streams-input
outputTopic: streams-output
enableMetadata: True
appId: ngm_streamer_APP
addTopicNameHeader: True
topology:
- stage: Custom
config:
  script: /home/openet/hookpoints/custom-hookpoint.js
```

``` javascript
var Processor = Java.type('org.apache.kafka.streams.processor.api.Processor');
var ProcessorSupplier = Java.type('org.apache.kafka.streams.processor.api.ProcessorSupplier');
var String = Java.type("java.lang.String");
var StandardCharsets = Java.type("java.nio.charset.StandardCharsets");

function onCustom(_stream) {
    print("==============Inside onCustom function====================");
    var streams = _stream
      .process(myProcessorSupplier)
      .branch(function (k, v) {
              return true;
          });
    return streams[0];
}


var myProcessorSupplier = new ProcessorSupplier({
  get: function() {
    return new Processor({
      context: null,

      init: function(context) {
        this.context = context;
      },

      process: function(record) {
        var k = record.key();
        var v = record.value();
        var h = record.headers();
        if (h.lastHeader("_topic").value() != null) {
          var input_topic = new String(h.lastHeader("_topic").value(), StandardCharsets.UTF_8);
          print("input topic name  : ", input_topic );
          v.put("offerName", input_topic);
        }
        this.context.forward(k, v);
	    },

      close: function() {
        // cleanup logic
      }
    });
  }
});
```
