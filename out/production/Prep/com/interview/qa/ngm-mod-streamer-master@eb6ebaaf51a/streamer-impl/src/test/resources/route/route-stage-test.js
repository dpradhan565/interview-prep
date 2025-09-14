var builtIn = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')
var timeManipulationBuiltIn = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')

function onRoute(_value, _headers) {
	var getLocalTime = timeManipulationBuiltIn.getLocalTime()
	print(getLocalTime)
	var LoggerFactory = Java.type("org.slf4j.LoggerFactory");
    var LOG = LoggerFactory.getLogger("onRoute");
    
    LOG.info('_headers: {}', _headers);
    
    var byteArrayCat = _headers.lastHeader("_categories").value();
    
    var _categories = deserialize(byteArrayCat)
    LOG.info('_categories: {}', _categories);
    
	var status_value = _value.get('status');
	var new_status = 'UPDATED-INITIAL';
	if (status_value == 'INITIAL') {
		_value.put('status', new_status);
	}
	
	var topic = "t0";
	if(_categories != null &&  _categories.contains("TH01")){
		topic = 'hookpoint-0';
		_headers.add("_categories", serialize("hookpoint-0"));
	}
	
	var arrCategories = deserialize(byteArrayCat).split(",")
    if(arrCategories.length == 3 && arrCategories[2] == 'CH004')
    {
		topic = "hookpoint-1"
	}
	
	return topic;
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