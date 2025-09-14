function onCustom(_stream) {
  return _stream.through('streams-other')
}

function onDuplicate(_eventId, _key, _avro) {
  var FileWriter = Java.type('java.io.FileWriter')
  var SimpleDateFormat = Java.type('java.text.SimpleDateFormat')
  var Date = Java.type('java.util.Date')
  var file = new FileWriter('/home/openet/duplicate.txt', true)
  var sdf = new SimpleDateFormat('yyyy/MM/dd HH:mm:ss')
  file.write(sdf.format(new Date))
  file.write(' - ')
  file.write(_avro.toString())
  file.write('\n')
  file.close()
}

function defineInitializer(_aggregate) {
  var HashMap = Java.type('java.util.HashMap')
  _aggregate.put('m1', new HashMap())
  return _aggregate
}

function defineAggregator(_key, _value, _aggregate) {
  print('Executing aggregator: key=' + _key + ' value=' + _value);
  var f1 = _value.get('f1')
  var f2 = _value.get('f2')
  var v1 = _value.get('v1')
  var v2 = _value.get('v2')
  var subAggr = _aggregate.get('m1')
  var Utf8 = Java.type('org.apache.avro.util.Utf8')
  var subAggrKey = new Utf8('{' + f1 + ',' + f2 + '}')
  var subAggrVal = subAggr.get(subAggrKey)
  if (subAggrVal == null) {
    var schema = _aggregate.getSchema().getField('m1').schema().getTypes().get(1).getValueType()
    var GenericData = Java.type('org.apache.avro.generic.GenericData')
    var avro = new GenericData.Record(schema)
    avro.put('f1', f1)
    avro.put('f2', f2)
    avro.put('v1', v1)
    avro.put('v2', v2)
  }
  else {
    var avro = subAggrVal
    avro.put('v1', avro.get('v1') + v1)
    avro.put('v2', avro.get('v2') + v2)
  }
  subAggr.put(subAggrKey, avro)
  _aggregate.put('m1', subAggr)
  return _aggregate
}

function defineReporter(_aggregate, _output) {
  print('Executing reporter: ' + _aggregate);
  var b1 = ''
  var subAggr = _aggregate.get('m1')
  subAggr.forEach(function(k,v) {
    b1 += v.get('f1') + '|' +
          v.get('f2') + '|' +
          v.get('v1') + '|' +
          v.get('v2') + ';'
  })
  _output.put('b1', b1)
  _output.put('f1', _aggregate.get('f1'))
  _output.put('f2', _aggregate.get('f2'))
  _output.put('v1', _aggregate.get('v1'))
  _output.put('v2', _aggregate.get('v2'))
  _output.put('s1_max', _aggregate.get('s1_max'))
  _output.put('s1_min', _aggregate.get('s1_min'))
  return _output
}

function defineComparator(_left, _right) {
  return _left.get('f1') < _right.get('f1') ? -1 : (_left.get('f1') == _right.get('f1') ? 0 : (_left.get('f1') == null ? -1 : 1));
}

function defineLookup(_key, _value, _stores) {
  var lookupKey = _value.get('f2').toString()
  var refA = _stores.get('refA')
  var refData = refA.get(lookupKey)
  var refVal = refData.get('f1')
  _value.put('f3', refVal)
  return _value
}
