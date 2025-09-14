function onCustom(_stream, _properties) {
    // imports
    var ValueMapper = Java.type('org.apache.kafka.streams.kstream.ValueMapper')
    var LoggerFactory = Java.type('org.slf4j.LoggerFactory');
    var logger = LoggerFactory.getLogger('custom-mapper');

    // value mapper
    var valueMapper = new ValueMapper(
        function (inputRecord) {
            if (inputRecord == null) {
                return [];
            }
            logger.warn('[SUCCESS] Processing input record = ' + inputRecord);

            var outputRecord = inputRecord;
            outputRecord.put("field2", outputRecord.get("field2") + "-success");
            logger.warn('[SUCCESS] Produces output record = ' + outputRecord);
            return outputRecord;
        }
    )

    return _stream.mapValues(valueMapper);
}