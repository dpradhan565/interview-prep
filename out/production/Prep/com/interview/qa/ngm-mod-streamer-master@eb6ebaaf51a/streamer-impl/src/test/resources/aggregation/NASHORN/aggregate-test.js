var IllegalStateException = Java.type('java.lang.IllegalStateException');
function ensureScriptEngine() {
    if (typeof Graal != 'undefined') {
        throw new IllegalStateException("GraalVM should not be used");
    }
}

function or(value, orValue) {
    if (value == null) {
        return orValue;
    } else {
        return value;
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
    return _aggregate;
}

function defineReporter(_aggregate, _output) {
    ensureScriptEngine();
    print("====== Report! ======");
    _output.put('f1', _aggregate.get('f1'));
    _output.put('f2', _aggregate.get('f2'));
    _output.put('f3', _aggregate.get('f3'));
    _output.put('v1', _aggregate.get('v1'));
    _output.put('v2', _aggregate.get('v2'));
    return _output;
}