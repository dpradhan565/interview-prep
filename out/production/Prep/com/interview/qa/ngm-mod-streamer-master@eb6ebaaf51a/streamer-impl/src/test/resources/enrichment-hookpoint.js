var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')

function defineLookup(_key, _value, _stores, _properties) {
    var lookupKey = _value.get('imsi').toString()
    print(lookupKey)
    var strLPad = builtIn.strLPad(lookupKey,'c','5')
    print(strLPad)
    var getDate = timeManipulationBuiltIn.getDate()
    print(getDate)
    var refOffers = _stores.get('refTableC')
    var refData = refOffers.floorEntry(lookupKey)
    var list=refData.getValue().get('recordList')
    for (var i = 0; i < list.length; i++) {
        var secondLookupKeyStart=list[i].get('range_start');
        var secondLookupKeyEnd=list[i].get('range_end');
        if (secondLookupKeyStart <= lookupKey && lookupKey <= secondLookupKeyEnd) {
            _value.put('marketCode', list[i].get('marketCode').toString())
            print('The value of enrichField is: ' + _value.get('marketCode'))
            break
        }
    }
    return _value;
}