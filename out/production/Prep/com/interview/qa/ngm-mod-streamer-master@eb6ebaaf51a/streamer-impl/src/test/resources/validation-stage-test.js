var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')

function onValidate(_key, _value, _headers) {
  var getDate = timeManipulationBuiltIn.getDate()
  var getLocalTime = timeManipulationBuiltIn.getLocalTime()
  print("inside the re sequencing stage "+getDate)
  print("inside the re sequencing stage "+getLocalTime)
  var builtInResult = builtIn.strEq(_value.get('f1'),'A')
  print("builtInResult ===> "+ builtInResult)
  var valResult = _value.get('f1') == 'A'
  print("valResult ===> "+ valResult)
  if (valResult) {
    _headers.add("type", "testValidation".getBytes());
    _headers.add("_categories", "VT03".getBytes());
  }

  return valResult
}