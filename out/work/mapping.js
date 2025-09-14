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
var SchemaParser = Java.type("org.apache.avro.Schema.Parser");
var GenericRecordBuilder = Java.type('org.apache.avro.generic.GenericRecordBuilder');
var File = Java.type("java.io.File");
var logger = LoggerFactory.getLogger('mapping.js');


var MBYTES = 1048576;  //1 MB = 1048576 Bytes

// UUIDs for key markers
var exceptionMarker = "0x23f2dbc7690746d7bf1518cc9e310810x0"
var nullMarker = "0x9ad81dc842154ee2841a06436550f5e3x0"

var errorTopic = null;
var errorCategory = null;
var successCategory = null;
var aggrPendingCategory = null;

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
                        var topic = this.context.topic();
                        var outRecord = processRecord(record, topic);
                        logger.info("outRecord::Returning output record:" + outRecord);
                        this.context.forward(outRecord);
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

function processRecord(record, topic) {
    var k = record.key();
    //var v = record.value();
    var h = record.headers();

    //var date = new Date(record.timestamp());
    var dateString = new Date(record.timestamp() * 1);
    var date = new Date(dateString);
    var year = date.getUTCFullYear();
    var month = ('0' + (date.getUTCMonth() + 1)).slice(-2);
    var day = ('0' + date.getUTCDate()).slice(-2);
    var hours = ('0' + date.getUTCHours()).slice(-2);
    var minutes = ('0' + date.getUTCMinutes()).slice(-2);
    var seconds = ('0' + date.getUTCSeconds()).slice(-2);
    var processDate = year + "" + month + "" + day + "" + hours + "" + minutes + "" + seconds;

    var outSchema = new SchemaParser().parse(new File("/home/openet/streamer-resources/aggregate.avsc"));
    logger.info("outSchema::Returning output outSchema : " + outSchema);
    var builder = new GenericRecordBuilder(outSchema);
    builder.set("imsi", "888888");
    builder.set("bid", "99999");
    builder.set("secondsOfUsage", "0");
    builder.set("bytesOfUsage", "0");
    builder.set("childCount", "1");
    builder.set("parentCount", "1");
    builder.set("dgSource", topic.split(".").pop());
    builder.set("specCode", "OMV-ERR-DES-A101");
    builder.set("fileName", topic.split(".").pop());
    builder.set("eventDate", processDate);
    builder.set("processDate", processDate);
    builder.set("msisdn", "0000000000");

    var outRecord = builder.build();
    logger.info("outRecord::Returning output record: " + outRecord);
    var olddgEventDate = null;
    var myValues = ['dgEventDate', 'imsi', 'bid', 'dgSource', 'categories', 'secondsOfUsage', 'bytesOfUsage', 'parentCount', 'childCount', 'childSeqNum', 'retryCount', 'msisdn'];

    for each(var val in myValues) {
        var vv = '_' + val;
        var headerValue = h.lastHeader(vv);
        if (headerValue != null) {
            var deserialized = deserialize(headerValue.value()).replace(/"/g, '');
            if (vv === "_dgEventDate") {
                olddgEventDate = deserialized;
                continue;
            } else if (vv === "_categories" && deserialized.includes("OMV-ERR-DES-A101")) {
                continue;
            } else if (vv === "_categories") {
                outRecord.put("specCode", deserialized);
            } else {
                outRecord.put(val, deserialized);
            }
        }
    }

    var origin = h.lastHeader("_origin");
    outRecord.put("fileName", origin ? deserialize(origin.value()).replace(/"/g, '') : outRecord.get("dgSource"));

    if (olddgEventDate != null) {
        outRecord.put("eventDate", olddgEventDate.slice(0, 14));
    }

    var seqNum = "1-1-1";
    var origin_seqnum = h.lastHeader("_origin_seqnum");
    var origin_type = h.lastHeader("_origin-type");
    var origin_taskid = h.lastHeader("_origin_taskid");

    if (origin_seqnum && origin_type && origin_taskid) {
        var origin_seqnum_value = deserialize(origin_seqnum.value()).replace(/"/g, '');
        var origin_type_value = deserialize(origin_type.value()).replace(/"/g, '');
        var origin_taskid_value = deserialize(origin_taskid.value()).replace(/"/g, '');
        var lastPart = origin_type_value.split("-").pop();
        seqNum = lastPart + "-" + origin_taskid_value + "-" + origin_seqnum_value;
    }

    outRecord.put("seqNum", seqNum);

    logger.info("finalRecord::Returning output record: " + outRecord);
    if (k == null) {
        k = "default"
    }
    return new Record(k, outRecord, record.timestamp());
}





function toString(arg) {
    return (arg != null) ? new java.lang.String(arg) : null;
}

function toLong(arg) {
    return (arg != null) ? new java.lang.Long(arg) : null;
}

function toDouble(arg) {
    return (arg != null) ? new java.lang.Double(arg) : null;
}

// Returns empty string if the given value is null
function emptyIfNull(val) {
    return (val != null) ? val : "";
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
    return (hdr !== null) ? bytesToString(hdr.value()) : null;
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


