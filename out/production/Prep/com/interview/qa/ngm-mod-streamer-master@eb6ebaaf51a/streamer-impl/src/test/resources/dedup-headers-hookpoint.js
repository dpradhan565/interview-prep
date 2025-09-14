
function onDuplicate(_key, _value) {
    var valueBytes = _value.headers().iterator().next().value();
    var valueString = new java.lang.String(valueBytes, java.nio.charset.StandardCharsets.UTF_8);
    if (valueString == "value") {
        _value.value().put("f1", "x");
        _value.value().put("f2", "x");
    }
    return _value.value();
}