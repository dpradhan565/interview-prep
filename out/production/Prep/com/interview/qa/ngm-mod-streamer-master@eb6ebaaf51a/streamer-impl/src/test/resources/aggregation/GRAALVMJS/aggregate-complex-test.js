var IllegalStateException = Java.type('java.lang.IllegalStateException');
function ensureScriptEngine() {
    if (typeof Graal == 'undefined') {
        throw new IllegalStateException("GraalVM should be used");
    }
}

function or(value, orValue) {
    if (value == null) {
        return orValue;
    } else {
        return value;
    }
}

var SafeNumberGenericRecord = Java.type('com.openet.odf.streamer.impl.utils.SafeNumberGenericRecord');
var Schema = Java.type('org.apache.avro.Schema');

function ensureRecord(_schema) {
    if (_schema.getType() == Schema.Type.RECORD) {
        return _schema;
    } else if (_schema.getType() == Schema.Type.UNION) {
        return _schema.getTypes()
                     .stream()
                     .filter(function(s) { return s.getType() == Schema.Type.RECORD;})
                     .findFirst()
                     .orElseThrow(function(){ return new IllegalStateException("Not a schema field");});
    } else {
        throw new IllegalStateException("Schema is not a record");
    }
}

function defineAggregator(_key, _value, _aggregate) {
    ensureScriptEngine();
    print("====== Aggregate! ======")
    _aggregate.put('f1', _value.get('f1'));
    _aggregate.put('f2', _value.get('f2'));
    _aggregate.put('f3', _value.get('f3'));
    _aggregate.put('v1', or(_aggregate.get('v1'), 0) + _value.get('v1'));
    _aggregate.put('v2', or(_aggregate.get('v2'), 0) + _value.get('v2'));
    var _complexAgg = _aggregate.get('complex');
    print("Complex Agg: " + _complexAgg);
    if (!_complexAgg) {
        _complexAgg = new SafeNumberGenericRecord(ensureRecord(_aggregate.getSchema().getField('complex').schema()));
    }
    var _complexValue = _value.get('complex');
    if (_complexValue != null) {
        _complexAgg.put('v1', or(_complexAgg.get('v1'), 0) + _complexValue.get('v1'));
        _complexAgg.put('v2', or(_complexAgg.get('v2'), 0) + _complexValue.get('v2'));
        if (_complexAgg.getSchema().getField('id') != null && _complexAgg.get('id') == null) {
            _complexAgg.put('id', _complexAgg.get('id'));
        }
    }
    _aggregate.put('complex', _complexAgg);
    return _aggregate;
}

function defineReporter(_aggregate, _output) {
    ensureScriptEngine();
    print("====== Report! ======")
    _output.put('f1', _aggregate.get('f1'));
    _output.put('f2', _aggregate.get('f2'));
    _output.put('f3', _aggregate.get('f3'));
    _output.put('v1', _aggregate.get('v1'));
    _output.put('v2', _aggregate.get('v2'));
    _output.put('complex', _aggregate.get('complex'));
    return _output;
}