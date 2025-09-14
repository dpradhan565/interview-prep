var RecordHeader = Java.type('org.apache.kafka.common.header.internals.RecordHeader');
var String = Java.type('java.lang.String');
function defineAggregator(_key, _value, _aggregate, _properties, _headers, _aggregateHeaders) {
    var concatResult = _aggregateHeaders.lastHeader("concatResult")

    var foo = _headers.lastHeader("foo")
    if (foo != null) {
        if (concatResult != null) {
            var resultValue = new String(concatResult.value()) + ", " + new String(foo.value())
            _aggregateHeaders.remove("concatResult")
            _aggregateHeaders.add(new RecordHeader("concatResult", resultValue.getBytes()))
        } else {
            _aggregateHeaders.add(new RecordHeader("concatResult", foo.value()))
        }
    }

    _aggregate.put("f1", "passedInScript")
    return _aggregate;
}