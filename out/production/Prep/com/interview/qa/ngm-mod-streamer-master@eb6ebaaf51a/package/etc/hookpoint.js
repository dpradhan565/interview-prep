function defineLookup(_key, _value, _stores, _properties) {

  var lookupKey = _value.get('offerId').toString()
  var secondLookupKey = _value.get('offerTime').toString()
  var refOffersKeyRange = _stores.get('refOffersKeyRange')
  var refOffersKey = _stores.get('refOffersKey')

  var refDataMap = refOffersKeyRange.get(lookupKey)

  var map = refDataMap.get("recordMap")
  for (var key in map) {
      print('key: '+ key);
      var refData = map.get(key)
      print('refData: '+ refData);

      var keyArray = key.toString().split(":")
      print('Range from: '+ keyArray[0] + ' to: ' +  keyArray[1])
      print ('And the second lookupKey: ' + secondLookupKey + ' to check if lies in this range')

      var secondLookupKeyStart = keyArray[0]
      var secondLookupKeyEnd = keyArray[1]
        if (secondLookupKeyStart <= secondLookupKey && secondLookupKey <= secondLookupKeyEnd) {
            _value.put('offerName', refData.get('offerName').toString() + ' + added 100GB more')
            print('The value of enrichField is: ' + refData.get('offerName'))
            break
        }
  }
  return _value
}