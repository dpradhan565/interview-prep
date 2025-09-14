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
         record.value().put("f2", "abc-new")
         this.context.forward(record)
       },

       close: function() {
         // Implement the cleanup logic here
       }
     }
  }
}

function onCustom(_stream, _properties) {
  streams = _stream.branch(function(k,v) { return v.get('f1') == "A" }, function(k,v) {return true})
  streams[0]
    .process(myProcessorSupplier)
    .to('custom-result-topic')
  return streams[1]
}