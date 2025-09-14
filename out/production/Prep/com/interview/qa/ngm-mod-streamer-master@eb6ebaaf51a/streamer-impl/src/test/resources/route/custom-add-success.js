function onCustom(_stream, _properties) {
    // imports
    var ProcessorSupplier = Java.type('org.apache.kafka.streams.processor.api.ProcessorSupplier');
    var Processor = Java.type('org.apache.kafka.streams.processor.api.Processor');
    var Record = Java.type('org.apache.kafka.streams.processor.api.Record');
    var LoggerFactory = Java.type('org.slf4j.LoggerFactory');
    var logger = LoggerFactory.getLogger('custom-mapper');

    // value mapper
    var supplier = new ProcessorSupplier({
        get: function () {
            return new Processor({
                context: null,
                init: function (context) {
                    this.context = context;
                },
                process: function (record) {
                    if (record == null) {
                        return;
                    }
                    logger.warn('[SUCCESS] Processing input record = ' + record);
                    var headers = record.headers();
                    print("headers: " + headers);
                    headers.add("RESULT", "SUCCESS".getBytes());
                    print("headers: " + headers);
                    print("Context is: " + this.context);
                    this.context.forward(new Record(record.key(), record.value(), record.timestamp(), headers));
                },
                close: function () {
                    // do nothing
                }
            });
        }
    });

    return _stream.process(supplier);
}