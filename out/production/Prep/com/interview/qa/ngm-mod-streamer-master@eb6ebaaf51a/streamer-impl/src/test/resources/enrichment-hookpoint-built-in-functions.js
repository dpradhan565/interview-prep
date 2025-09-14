function defineLookup(_key, _value, _stores, _properties) {
    print('stores: '+ _stores);

    var lookupKey = _value.get('f1').toString()
    print('lookupKey: '+ lookupKey);

    var refOffers = _stores.get('ref-a-table')
    var refData = refOffers.get(lookupKey)
    print('refData: ' + refData)

    var refVal = refData.get('x1')
    _value.put('x1', refVal)
    return _value
}