var LOG_NAME = "com.openet.odf.streamer.impl.stages.MappingStageTest.nestedMultipleLevelObjectsMappingArrayToArray";
var GenericRecordBuilder = Java.type("org.apache.avro.generic.GenericRecordBuilder")
var ArrayList = Java.type("java.util.ArrayList")
var Schema = Java.type("org.apache.avro.Schema")
var SchemaBuilder = Java.type("org.apache.avro.SchemaBuilder")
var Arrays = Java.type("java.util.Arrays")
var GenericRecord = Java.type("org.apache.avro.generic.GenericRecord")

function mapUsableGadgets(_originalArrGadgets) {
	log("info", "======================================== oriGadgets" + _originalArrGadgets);
	var _copyArrGadgets = new ArrayList(_originalArrGadgets);
	
	var gadgetMin = SchemaBuilder.record("gadgetMin").fields()
	    			.optionalBoolean("smartdevice")
	    	    	.optionalString("brandAndType")
	    	    	.name("apps").type().array().items().stringBuilder().endString().noDefault()
	    	    	.endRecord();
	    	
	var outputSchema = SchemaBuilder
	    	    	.record("OutputUser").namespace("com.avro.mapper")
	    	    	.fields()
	    	    	.name("gadgetsMinimal").type().array().items(gadgetMin)
	    	    	.noDefault()
	    	    	.endRecord();
					
	var gadgetTemps = new ArrayList();
					
	log("info", "_originalArrGadgets.length: " + _originalArrGadgets.length);
	
	for(var i = 0; i < _originalArrGadgets.length; i++){
		log("info", "_copyArrGadgets.get(" + i + ").getSchema(): " + _copyArrGadgets.get(0).getSchema());
		
		
		var touchscreen = _copyArrGadgets.get(i).get("touchscreen");
		log("info", "_copyArrGadgets.get(i).get(\"touchscreen\"): " + _copyArrGadgets.get(i).get("touchscreen"));
		var usingmicrochip = _copyArrGadgets.get(i).get("usingmicrochip");
		log("info", "using microchip: " + usingmicrochip);
		var brand = _copyArrGadgets.get(i).get("brand");
		log("info", "brand: " + brand);
		var name = _copyArrGadgets.get(i).get("name");
		log("info", "name: " + name);
		var apps = _copyArrGadgets.get(i).get("apps");
		log("info", "apps: " + apps);
		
		var smartdevice = touchscreen && usingmicrochip;
		
		log("info", "setting gadgets");
			
		var gadgetTemp = new GenericRecordBuilder(gadgetMin)
			.set("smartdevice", smartdevice)
			.set("brandAndType", brand + " " + name)
			.set("apps", apps)
			.build();
						
		log("info", "gadgetMin: " + gadgetTemp);
		
		gadgetTemps.add(gadgetTemp);
	}
	
	var outputTemp = new GenericRecordBuilder(outputSchema)
			.set("gadgetsMinimal", gadgetTemps)
			.build();
	log("info", "gadgetsMinimal contents: " + outputTemp);

	return outputTemp.get("gadgetsMinimal");
}

/**
 * @param {string} level Logging level
 * @param {string} message Log mesage
 */
// NOTE: Define LOG_NAME where this logger is used.
function log(level, message) {
	logWithName(LOG_NAME, level, message);
}

function isDebugEnabled(name) {
	try {
		var LoggerFactory = Java.type('org.slf4j.LoggerFactory');
		var logger = LoggerFactory.getLogger(name);
		return logger.isDebugEnabled();
	} catch (e) {
		print('Error: ' + e);
	}

	return false;
}

function logMsg(name, level, message) {
	try {
		var LoggerFactory = Java.type('org.slf4j.LoggerFactory');
		var logger = LoggerFactory.getLogger(name);
		if (level == 'info') {
			logger.info(message);
		} else if (level == 'debug') {
			logger.debug(message);
		} else if (level == 'error') {
			logger.error(message);
		} else if (level == 'warn') {
			logger.warn(message);
		} else {
			logger.warn('Invalid log level: level=' + level);
			logger.warn(message);
		}
	} catch (e) {
		print('Error: ' + e);
		print('Message[' + level + ']: ' + message);
	}
}

function logWithName(name, level, message) {
	logMsg(name, level, message);
}