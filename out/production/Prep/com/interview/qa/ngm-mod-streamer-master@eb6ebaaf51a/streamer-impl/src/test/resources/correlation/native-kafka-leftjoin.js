var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
var SchemaBuilder = Java.type("org.apache.avro.SchemaBuilder")
var JoinWindows = Java.type("org.apache.kafka.streams.kstream.JoinWindows")
var Duration = Java.type("java.time.Duration");
var GenericData = Java.type("org.apache.avro.generic.GenericData");
var StreamJoined = Java.type("org.apache.kafka.streams.kstream.StreamJoined");
var Serdes = Java.type("org.apache.kafka.common.serialization.Serdes");
var GenericAvroSerde = Java.type("io.confluent.kafka.streams.serdes.avro.GenericAvroSerde");
var CorrelationStageTest = Java.type("com.openet.odf.streamer.impl.stages.CorrelationStageTest");
var Schema = Java.type("org.apache.avro.Schema");
var File = Java.type("java.io.File");
var HashMap = Java.type("java.util.HashMap");
var ValueJoiner = Java.type("org.apache.kafka.streams.kstream.ValueJoiner");

function readSchema(pathToFile) {
    return new Schema.Parser().parse(new File(CorrelationStageTest.class.getResource(pathToFile).toURI()));
}


function valueJoiner(leftValue, rightValue) {
    var schema = (leftValue != null ? leftValue : rightValue).getSchema();
    var outputSchema = SchemaBuilder.record("corr")
                                    .namespace("com.amdocs.andf")
                                    .fields()
                                        .name("left").type().optional().type(schema)
                                        .name("right").type().optional().type(schema)
                                    .endRecord();
    var newValue = new GenericData.Record(outputSchema);
    newValue.put("left", leftValue);
    newValue.put("right", rightValue);
    return newValue;
}

function defineCorrelation(_left, _right) {
    var getDate = timeManipulationBuiltIn.getDate()
    print(getDate)

    var avroSerdeConfig = new HashMap();
    var avroSerde = new GenericAvroSerde();
    avroSerdeConfig.put("schema.registry.url", "mock://dummy");
    var schemaRegitryUrl = builtIn.strPad(avroSerdeConfig.get("schema.registry.url"),'1','13')
    avroSerdeConfig.put("schema.registry.url", schemaRegitryUrl);
    avroSerde.configure(avroSerdeConfig, false);

    return _left.leftJoin(_right,
                          new ValueJoiner(valueJoiner),
                          JoinWindows.of(Duration.ofMinutes(10)),
                          StreamJoined.with(Serdes.String(), avroSerde, avroSerde)
                                      .withName("merged-window"));
}
