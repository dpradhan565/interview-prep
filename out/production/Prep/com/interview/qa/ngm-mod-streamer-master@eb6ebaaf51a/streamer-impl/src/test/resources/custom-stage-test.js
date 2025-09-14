//var Transformer = Java.type('org.apache.kafka.streams.kstream.Transformer');
//var KeyValue = Java.type('org.apache.kafka.streams.KeyValue');
//var TransformerSupplier = Java.type('org.apache.kafka.streams.kstream.TransformerSupplier')
//
//var myTransformer = new Transformer() {
//  init: function() {
//    // Implement the initialization logic here
//  },
//
//  transform: function(key, value) {
//    // Implement the transformation logic here
//    value.put("f3", "ccc-new")
//    return new KeyValue(key, value);
//  },
//
//  close: function() {
//    // Implement the cleanup logic here
//  }
//};
//
//var myTransformerSupplier = new TransformerSupplier() {
//  get: function() {
//    return myTransformer
//  }
//}
//
//function onCustom(_stream, _properties) {
//  streams = _stream.branch(function(k,v) { return v.get('f1') == "B" }, function(k,v) {return true})
//  streams[0]
//    .transform(myTransformerSupplier)
//    .to('custom-result-topic-B')
//  return streams[1]
//}
var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')

var Processor = Java.type('org.apache.kafka.streams.processor.api.Processor');
var ProcessorSupplier = Java.type('org.apache.kafka.streams.processor.api.ProcessorSupplier');
var KeyValue = Java.type('org.apache.kafka.streams.KeyValue');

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
    if(_properties != null && _properties == " "){
        var strLPad = builtIn.strLPad(_properties.get('key_test'),'c','12')
    }
    var getDate = timeManipulationBuiltIn.getDate()
    print(getDate)
    streams = _stream.branch(function(k,v) { return v.get('f1') == "B" }, function(k,v) {return true})
    streams[0]
        .process(myProcessorSupplier)
        .to('custom-result-topic-B')
  return streams[1]
}