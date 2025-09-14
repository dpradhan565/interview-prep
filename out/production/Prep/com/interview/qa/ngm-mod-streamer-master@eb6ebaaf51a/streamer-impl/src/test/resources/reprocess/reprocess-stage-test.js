var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')

function onReprocess(_key, _value, _properties, _headers) {
	print("inside reprocess")
	if(_key!=null || _key!=''){
		var strLPad = builtIn.strLPad(_key,'c','2')
		print(strLPad)
	}
	var getDate = timeManipulationBuiltIn.getDate()
	print(getDate)
	var LoggerFactory = Java.type("org.slf4j.LoggerFactory");
    var LOG = LoggerFactory.getLogger("onRoute");
    var ByteBuffer = Java.type("java.nio.ByteBuffer");
    var HeaderHelper = Java.type("com.openet.odf.streamer.impl.utils.HeaderHelper");
    
    LOG.info('_headers: {}', HeaderHelper._headersToString(_headers));
    
	var status_value = _value.get('status');
	var new_status = 'UPDATED-INITIAL';
	if (status_value == 'INITIAL') {
		_value.put('status', new_status);
		_headers.add("_statusUpdated", serialize("TRUE"));
	}
	
	LOG.info("Headers contents ==========>: {}", _headers);
	var headerCount = 0;
	try{
		wrap = ByteBuffer.wrap(_headers.lastHeader("_processing-count_streamerUniTest").value());
		headerCount = wrap.getInt();
		LOG.info("headerCount is: {}", headerCount);
		if(headerCount > 0){
			var currentStat = _value.get("status");
			_value.put("status", currentStat + "_reprocess_" + headerCount);
		}
	}
	catch(e){
		LOG.warn("Got problem here: ", e);
		//do nothing
	}
	
	var byteArrayCat = _headers.lastHeader("_categories").value();
	var _categories = deserialize(byteArrayCat);
	if(_categories != null){
		var _message = _value.get("_message");
		LOG.info("_message: {}.", _message);
		if(_message != null){
			if(!String(_message).contains(_categories)){
				_value.put("_message", _message + "," + _categories);
			}
		}
		else{
			_value.put("_message", _categories);
		}
	} 
	return _value;
}

function deserialize(byteArray){
	var serdes = Java.type("com.openet.odf.streamer.impl.serdes.RecordHeaderSerdes")
	
	if(byteArray != null){
		return serdes.deserialize(byteArray);
	}
	return null;
}

function serialize(str) {
	var charset = Java.type("java.nio.charset.StandardCharsets")
    return str.getBytes(charset.UTF_8);
}


function bytesToInt(byteArray) {
    var intVal = 0;
    for (var i = byteArray.length - 1; i >= 0; i--) {
        intVal = (intVal * 256) + byteArray[i];
    }

    return intVal;
}