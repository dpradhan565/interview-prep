//load("/home/openet/streamer-resources/common.js")
var LoggerFactory = Java.type('org.slf4j.LoggerFactory');
var KeyValueMapper = Java.type("org.apache.kafka.streams.kstream.KeyValueMapper");
var KeyValue = Java.type("org.apache.kafka.streams.KeyValue");
var GenericData = Java.type('org.apache.avro.generic.GenericData');
var Schema = Java.type('org.apache.avro.Schema');
var Field = Java.type('org.apache.avro.Schema.Field');
var Record = Java.type("org.apache.kafka.streams.processor.api.Record");
var Processor = Java.type('org.apache.kafka.streams.processor.api.Processor');
var ProcessorSupplier = Java.type('org.apache.kafka.streams.processor.api.ProcessorSupplier');
var Headers = Java.type('org.apache.kafka.common.header.Headers');
var RecordHeaders = Java.type('org.apache.kafka.common.header.internals.RecordHeaders');
var Header = Java.type('org.apache.kafka.common.header.Header');

var logger = LoggerFactory.getLogger('splitting.js');

// UUIDs for key markers
var exceptionMarker = "0x23f2dbc7690746d7bf1518cc9e310810x0"
var nullMarker = "0x9ad81dc842154ee2841a06436550f5e3x0"

var errorTopic = null;
var errorCategory = null;

// Custom stage hookpoint
function onCustom(_stream, _properties) {

  errorTopic = _properties.get("stage-error-topic");
  errorCategory = _properties.get("omv-oms-stage-error-category");

  //return processStream(_stream);
  var outStream = processStream(_stream);

  var outBranches = outStream.branch(exceptionBranch, defaultBranch);

  outBranches[0]
    .map(function (k, v) {
      return new KeyValue(unmarkKey(k, exceptionMarker), v);
    })
    .to(function (k, v) {
      logger.info("Sending record to : {}", errorTopic)
      return errorTopic;
    })

  return outBranches[1];
}

function markKey(key, marker) {
  if (key == null) {
    key = nullMarker;
  }
  return marker + key;
}

function unmarkKey(key, marker) {
  if (key == null || typeof key != "string") {
    return key;
  }
  key = key.replace(marker, "");
  return (key == nullMarker) ? null : key;
}

function hasMarker(key, marker) {
  return (key != null && key.toString().indexOf(marker) == 0);
}

function exceptionBranch(key, value) {
  return hasMarker(key, exceptionMarker);
}

function defaultBranch(key, value) {
  return true;
}

function deserialize(byteArray) {
  var serdes = Java.type("com.openet.odf.streamer.impl.serdes.RecordHeaderSerdes")
  if (byteArray != null) {
    return serdes.deserialize(byteArray);
  }
  return null;
}
// Custom stream processor
function processStream(stream) {

  return stream.process(new ProcessorSupplier() {
    get: function () {
      return new Processor() {
        context: null,

          init: function(context) {
            this.context = context;
          },

        process: function(record) {
          try {
            // Implement the processing logic here
            var k = record.key();
            var v = record.value();
            var h = record.headers();
          //  k = unmarkKey(k);
            var map = {};
            var categories = v.get("specCode");
            var tempCatArr = []
            if (categories != null) {
              tempCatArr = categories.split(",");
            }
            var categoriesArray = [];
            var stageError = false;
            var stream = null;
            var seq = null;
            var hasCalAgg = false;
            var hasNegCalAgg = false;
            var hasCalRyc = false;
            var hasNegCalRyc = false;
            var stgErrCat = null;
            for (var j = 0; j < tempCatArr.length; j++) {
              var specCode = tempCatArr[j];

              if (specCode.indexOf("-ERR-STG-") != -1) {
                // categoriesArray = [];
                stgErrCat = specCode;
                stream = specCode.split("-ERR-STG-")[0];
                seq = specCode.split("-ERR-STG-")[1];
                break;
              }
            }
            if (stgErrCat != null) {
              logger.info("Contains stage error: ");
              for (var m = 0; m < tempCatArr.length; m++) {
                var code = tempCatArr[m];

                hasCalAgg = code.indexOf("-CAL-AGG-") != -1;
                hasNegCalAgg = code.indexOf("-CAL-AGG-") != -1 && code.startsWith("-");
                hasCalRyc = code.indexOf("-CAL-RYC-") != -1;
                hasNegCalRyc = code.indexOf("-CAL-RYC-") != -1 && code.startsWith("-");

                if (hasCalAgg && !hasNegCalAgg) {
                  logger.info("Inside condition: hasCalAgg && !hasNegCalAgg");
                  categoriesArray = [stgErrCat, "-" + stream + "-CAL-AGG-" + seq];
                } else if (hasNegCalAgg) {
                  logger.info("Inside condition: hasNegCalAgg");
                  categoriesArray = [stgErrCat, "-" + stream + "-CAL-AGG-" + seq];
                } else if (hasCalRyc && !hasNegCalRyc) {
                  logger.info("Inside condition: hasCalRyc && !hasNegCalRyc");
                  categoriesArray = [stgErrCat, "-" + stream + "-CAL-RYC-" + seq];
                } else if (hasNegCalRyc) {
                  logger.info("Inside condition: hasNegCalRyc");
                  categoriesArray = [stgErrCat, "-" + stream + "-CAL-RYC-" + seq];
                }
                logger.info("Removed headers other than stg/ryc/agg");
              }
            }
            if (categoriesArray.length == 0) {
              logger.info("Send all headers");
              categoriesArray = tempCatArr;
            }
            logger.info("Check for AGGREGATE_UUID in headers");
            var headersArr = h.toArray();
            logger.info("Headers:" + h);
            logger.info("Headers Array:" + headersArr);
            for (var i = 0; i < headersArr.length; i++) {
              var header = headersArr[i];
              logger.info("For each header in headers:" + header);
              var headerKey = header != null ? header.key() : null;
              logger.info("For each headerKey in headers:" + headerKey);
              var key = headerKey != null ? String(headerKey) : null;
              logger.info("For each key in headers:" + key);
              try {
                if (key != null && key.indexOf("AGGREGATE_UUID") != -1) {
                  var deserialized = deserialize(header.value());
                  logger.info("AGGREGATE_UUID Header added in map: {}", key + ":" + deserialized);
                  map[key] = deserialized;
                }
              } catch (e) {
                logger.error("Failed to deserialize header value for key {}: {}", key, e);
              }
            }
            logger.info("Check categoriesArray:");
            logger.info("categoriesArray size:" + categoriesArray.length);
            logger.info("categoriesArray:" + categoriesArray);

            while (categoriesArray.length > 0) {
              logger.info("For each category, split:");
              if (categoriesArray[0] != null && categoriesArray[0] != "" && categoriesArray[0].indexOf("-CAL-AGG-") != -1) {
                var categorySuffix = categoriesArray[0].split("-CAL-AGG-")[1];
                logger.info("categorySuffix:" + categorySuffix);
                var mapKey = "AGG-" + categorySuffix + "AGGREGATE_UUID";
                logger.info("mapKey generated for map lookup:" + mapKey);
                var aggKey = map[mapKey];
                logger.info("aggKey found in map:" + aggKey);
                if (aggKey != null) {
                  logger.info("aggKey added:" + aggKey);
                  v.put("aggKey", aggKey);
                }else{
                  logger.info("aggKey is empty:");
                  v.put("aggKey", null);
                }

              }

              if (categoriesArray[0].startsWith("-")) {
                logger.info("Negative Category");
                v.put("specCode", categoriesArray[0].slice(1));

                if (v.get("parentCount") != '0' && v.get("parentCount") != null && v.get("parentCount") != "null" && !(v.get("parentCount").toString().startsWith("-"))) {

                  var parentCount = "-" + v.get("parentCount");

                  v.put("parentCount", parentCount);

                }

                if (v.get("childCount") != '0' && v.get("childCount") != null && v.get("childCount") != "null" && !(v.get("childCount").toString().startsWith("-"))) {

                  var childCount = "-" + v.get("childCount");

                  v.put("childCount", childCount);

                }

                if (v.get("secondsOfUsage") != '0' && v.get("secondsOfUsage") != null && v.get("secondsOfUsage") != "null" && !(v.get("secondsOfUsage").toString().startsWith("-"))) {

                  var secondsOfUsage = "-" + v.get("secondsOfUsage");

                  v.put("secondsOfUsage", secondsOfUsage);

                }

                if (v.get("bytesOfUsage") != '0' && v.get("bytesOfUsage") != null && v.get("bytesOfUsage") != "null" && !(v.get("bytesOfUsage").toString().startsWith("-"))) {

                  var bytesOfUsage = "-" + v.get("bytesOfUsage");

                  v.put("bytesOfUsage", bytesOfUsage);

                }

                if (v.get("retryCount") != '0' && v.get("retryCount") != null && v.get("retryCount") != "null" && !(v.get("retryCount").toString().startsWith("-"))) {

                  var retryCount = "-" + v.get("retryCount");

                  v.put("retryCount", retryCount);

                }

              }

              else {
                logger.info("Positive Category");
                v.put("specCode", categoriesArray[0]);

                if (v.get("parentCount") != '0' && v.get("parentCount") != null && v.get("parentCount") != "null" && (v.get("parentCount").toString().startsWith("-"))) {

                  var parentCount = v.get("parentCount").toString().slice(1);

                  v.put("parentCount", parentCount);

                }

                if (v.get("childCount") != '0' && v.get("childCount") != null && v.get("childCount") != "null" && (v.get("childCount").toString().startsWith("-"))) {

                  var childCount = v.get("childCount").toString().slice(1);

                  v.put("childCount", childCount);

                }

                if (v.get("secondsOfUsage") != '0' && v.get("secondsOfUsage") != null && v.get("secondsOfUsage") != "null" && (v.get("secondsOfUsage").toString().startsWith("-"))) {

                  var secondsOfUsage = v.get("secondsOfUsage").toString().slice(1);

                  v.put("secondsOfUsage", secondsOfUsage);

                }

                if (v.get("bytesOfUsage") != '0' && v.get("bytesOfUsage") != null && v.get("bytesOfUsage") != "null" && (v.get("bytesOfUsage").toString().startsWith("-"))) {

                  var bytesOfUsage = v.get("bytesOfUsage").toString().slice(1);;

                  v.put("bytesOfUsage", bytesOfUsage);

                }

                if (v.get("retryCount") != '0' && v.get("retryCount") != null && v.get("retryCount") != "null" && (v.get("retryCount").toString().startsWith("-"))) {

                  var retryCount = v.get("retryCount").toString().slice(1);;

                  v.put("retryCount", retryCount);

                }

              }

              categoriesArray = categoriesArray.slice(1);
              logger.info("Forwarding record");
              this.context.forward(record.withKey(k).withHeaders(new RecordHeaders()));
            }
          }
          catch (e) {
            //logException(e, record);
            var msg = "(Record Key: " + record.key() + " Value: " + record.value() +
              " Headers: " + headersToString(record.headers()) + ")";
            logException(e, "processStream::process", msg);

            var markedKey = markKey(record.key(), exceptionMarker);
            var headers = record.headers();
            var categoryStr = errorCategory;
            addNewHeaderCategory(headers, categoryStr);
            this.context.forward(record.withKey(markedKey));
          }
        },

        close: function() { }
      }
    }
  });
}


function upsertHeader(headers, key, value) {   
    if (value !== null) {
        value = value.toString().getBytes();
    }
    headers.remove(key);
    headers.add(key, value);
}

function toString(arg) {
    return (arg != null)? new java.lang.String(arg) : null;
}

function toLong(arg) {
    return (arg != null)? new java.lang.Long(arg) : null;
}

function toDouble(arg) {
    return (arg != null)? new java.lang.Double(arg): null;
}

// Returns empty string if the given value is null
function emptyIfNull(val) {
  return (val != null)? val : "";
}

function bytesToString(byteArray) {
    return (byteArray != null) ? new java.lang.String(byteArray) : null;
}

function stringToBytes(str) {
    return (str != null) ? str.getBytes() : null;
}

// Returns value of the header with specified key in given record heaaders.
// Returns null if the specified header does not exists.  
function getHeaderValue(headers, key) {
    var hdr = headers.lastHeader(key);
    return (hdr !== null)? bytesToString(hdr.value()) : null;
}

// If the header with specified key already exists, updates it with the given value.
// Else, inserts a new header with specified key and value.
function upsertHeader(headers, key, value) {   
    if (value !== null) {
        value = value.toString().getBytes();
    }
    headers.remove(key);
    headers.add(key, value);
}

// Adds a new category value to the _categories header in the specified record headers. 
// This will result in duplicates if the specifed category already exists in _categories header
function addNewHeaderCategory(headers, category) {
    var categoriesValue = "";
    var categoryHeader = headers.lastHeader("_categories");
    if (categoryHeader !== null) {
        categoriesValue = emptyIfNull(bytesToString(categoryHeader.value()));
        // categoriesValue = emptyIfNull(bytesToUTF8String(categoryHeader.value()));
    }
    
    if (categoriesValue !== "") {
        categoriesValue += ",";
    }
    categoriesValue += category;
    
    headers.remove("_categories");
    headers.add("_categories", stringToBytes(categoriesValue));
}

