function defineAggregator(_value, _number, _text) {
    var Assertion = Java.type('org.junit.jupiter.api.Assertions')
    var mapFieldMap = _value.get('mapFieldMap')
    print('mapFieldMap: ' + mapFieldMap)
    for (var key in mapFieldMap) {
        print('mapFieldMap.key: {' + key + '} with class {' + key.getClass() + '}')
        Assertion.assertEquals('class java.lang.String', key.getClass().toString())
        for (var key2 in mapFieldMap.get(key)) {
            print('mapFieldMap.value.key: {' + key2 + '} with class {' + key2.getClass() + '}')
            Assertion.assertEquals('class java.lang.String', key2.getClass().toString())
            break
        }
        break
    }
    var nestedRecord = _value.get('nestedRecord')
    for (var key in nestedRecord.get('n3map')) {
        print('n3map.key: {' + key + '} with class {' + key.getClass() + '}')
        Assertion.assertEquals('class java.lang.String', key.getClass().toString())
        break
    }
    var arrayFieldMap = _value.get('arrayFieldMap')
    for (var key in arrayFieldMap.get(0)) {
        print('arrayFieldMap[0].key: {' + key + '} with class {' + key.getClass() + '}')
        Assertion.assertEquals('class java.lang.String', key.getClass().toString())
        break
    }
    return _value
}