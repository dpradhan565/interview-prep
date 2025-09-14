function testIsGraceActive(_value) {
    return _value.isGraceActive();
}

function testIsGraceExtended(_value) {
    return _value.isGraceExtended();
}

function testExtendAndCheckGrace(_value) {
    _value.extendGrace();
    return _value.isGraceExtended();
}

function testGetSchema(_value) {
    return _value.getSchema();
}

function testGetValue(_value, key) {
    return _value.get(key);
}

function testExecAndReturn(_value) {
    _value.getSchema();
    return _value;
}