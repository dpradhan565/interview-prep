var Utf8 = Java.type('org.apache.avro.util.Utf8')
var AvroWalker = Java.type('com.openet.odf.streamer.impl.utils.AvroWalker')
var String = Java.type('java.lang.String')
var HashMap = Java.type('java.util.HashMap')
var Long = Java.type('java.lang.Long')
var ChronoUnit = Java.type('java.time.temporal.ChronoUnit')
var DateTimeFormatter = Java.type('java.time.format.DateTimeFormatter')
var Pattern = Java.type('java.util.regex.Pattern')
var OffsetDateTime = Java.type('java.time.OffsetDateTime')
var ZonedDateTime = Java.type('java.time.ZonedDateTime')
var ZoneId = Java.type('java.time.ZoneId')
var RecordHeaders = Java.type('org.apache.kafka.common.header.internals.RecordHeaders')
var HeaderHelper = Java.type('com.openet.odf.streamer.impl.utils.HeaderHelper')
var String = Java.type('java.lang.String')
var RuntimeException = Java.type('java.lang.RuntimeException')
var GenericRecord = Java.type('org.apache.avro.generic.GenericRecord')

var ASN1_DATE_TIME_FORMAT = "YYYYMMDDhhmmssShhmm";
var OFFSET_DATE_TIME_FORMAT = "yyyyMMddHHmmssZ";
var DATE_TIME_FORMAT_REGEX = "^(?:[\\w\\s-/:/.]+){1}([\\w*])";
var FIELDS_WITH_SIGN_REGEX = "(?<=\\.)<[\\w\\.]*>[+-]<[\\w\\.]*>(?=$)";
var FIELD_NAME_REGEX = "(?<=^<)[\\w\\.]*(?=>$)";
var CALCULATED_FIELD_WITH_DATE_TIME_FORMAT = "^(?:[\\w/\\s-/:/.]+){0,1}\\.{0,1}<[\\w\\.]*>[+-]<[\\w\\.]*>$"

function defineKeyMapper(_key, _value, _properties, _headers) {
    print('defineKeyMapper');
    var walker = new AvroWalker(_value)

    var AUDIT_RECORD_DG_PATH = _properties.getProperty('auditRecordDgPath') == null ? 'fields' : _properties.getProperty('auditRecordDgPath')
    var CONFIGURABLE_DATA_RECORD_FIELD_PATH = _properties.getProperty('configurableDataRecordFieldPath') == null ? 'fields' : _properties.getProperty('configurableDataRecordFieldPath')
    var AUDIT_RECORD_DG_KEY_FIELD_NAME = _properties.getProperty('auditRecordDgKeyFieldName') == null ? 'dg.key' : _properties.getProperty('auditRecordDgKeyFieldName')
    var CONFIGURABLE_DATA_RECORD_FIELD_NAME = _properties.getProperty('configurableDataRecordFieldName') == null ? 'sid' : _properties.getProperty('configurableDataRecordFieldName')
    var CONFIGURABLE_DATA_RECORD_HEADER_PATH = _properties.getProperty('headerKeyCategoryPath') == null ? '_categories' : _properties.getProperty('headerKeyCategoryPath')

    var definedKey
    var headersObjArray = new RecordHeaders(_headers);
    if (HeaderHelper.getHeaderValueByKey(headersObjArray, CONFIGURABLE_DATA_RECORD_HEADER_PATH) != null) {
        var dataRecordMap = walker.traverse(CONFIGURABLE_DATA_RECORD_FIELD_PATH).get()
        definedKey = getHeaders(_properties, _headers, CONFIGURABLE_DATA_RECORD_HEADER_PATH)
        if (dataRecordMap instanceof GenericRecord) {
            definedKey = definedKey + "," + dataRecordMap.get(new String(CONFIGURABLE_DATA_RECORD_FIELD_NAME))
        } else if (dataRecordMap instanceof HashMap && dataRecordMap.containsKey(new Utf8(CONFIGURABLE_DATA_RECORD_FIELD_NAME))) {
            definedKey = definedKey + "," + dataRecordMap.get(new Utf8(CONFIGURABLE_DATA_RECORD_FIELD_NAME))
        } else {
            definedKey = null;
        }
    } else {
        var auditRecordMap = walker.traverse(AUDIT_RECORD_DG_PATH).get()
        definedKey = auditRecordMap.get(new Utf8(AUDIT_RECORD_DG_KEY_FIELD_NAME))
    }
    return new String(definedKey)
}


function defineInitializer(_aggregate, _properties) {
    print('defineInitializer');
    return _aggregate
}

function defineAggregator(_key, _value, _aggregate, _properties, _headers) {
    print('Executing aggregator: key=' + _key + ' value=' + _value);
    var AUDIT_RECORD_COUNT_PATH = _properties.getProperty('auditRecordCountPath') == null ? 'fields' : _properties.getProperty('auditRecordCountPath')
    var AUDIT_RECORD_COUNT_FIELD_NAME = _properties.getProperty('auditRecordCountFieldName') == null ? 'count' : _properties.getProperty('auditRecordCountFieldName')
    var AUDIT_RECORD_SUBSCRIBER_IDENTIFIER_PATH = _properties.getProperty('auditRecordSubscriberIdentifierPath') == null ? 'fields' : _properties.getProperty('auditRecordSubscriberIdentifierPath')
    var AUDIT_RECORD_SUBSCRIBER_IDENTIFIER_FIELD_NAME = _properties.getProperty('auditRecordSubscriberIdentifierFieldName') == null ? 'imsi' : _properties.getProperty('auditRecordSubscriberIdentifierFieldName')
    var AUDIT_RECORD_SOU_PATH = _properties.getProperty('auditRecordSouPath') == null ? 'fields' : _properties.getProperty('auditRecordSouPath')
    var AUDIT_RECORD_SOU_FIELD_NAME = _properties.getProperty('auditRecordSouFieldName') == null ? 'secondsOfUsage' : _properties.getProperty('auditRecordSouFieldName')
    var AUDIT_RECORD_MOU_PATH = _properties.getProperty('auditRecordMouPath') == null ? 'fields' : _properties.getProperty('auditRecordMouPath')
    var AUDIT_RECORD_MOU_FIELD_NAME = _properties.getProperty('auditRecordMouFieldName') == null ? 'minutesOfUsage' : _properties.getProperty('auditRecordMouFieldName')
    var AUDIT_RECORD_BOU_PATH = _properties.getProperty('auditRecordBouPath') == null ? 'fields' : _properties.getProperty('auditRecordBouPath')
    var AUDIT_RECORD_BOU_FIELD_NAME = _properties.getProperty('auditRecordBouFieldName') == null ? 'ccTotalOctets' : _properties.getProperty('auditRecordBouFieldName')

    var CONFIGURABLE_DATA_RECORD_FIELD_PATH = _properties.getProperty('configurableDataRecordFieldPath') == null ? 'fields' : _properties.getProperty('configurableDataRecordFieldPath')
    var CONFIGURABLE_DATA_RECORD_FIELD_NAME = _properties.getProperty('configurableDataRecordFieldName') == null ? 'imsi' : _properties.getProperty('configurableDataRecordFieldName')
    var DATA_RECORD_COUNT_FIELD_NAME = _properties.getProperty('dataRecordCountFieldName') == null ? '_categories_count' : _properties.getProperty('dataRecordCountFieldName')
    var DATA_RECORD_SOU_PATH = _properties.getProperty('dataRecordSouPath') == null ? 'fields' : _properties.getProperty('dataRecordSouPath')
    var DATA_RECORD_SOU_FIELD_NAME = _properties.getProperty('dataRecordSouFieldName') == null ? 'secondsOfUsage' : _properties.getProperty('dataRecordSouFieldName')
    var DATA_RECORD_MOU_PATH = _properties.getProperty('dataRecordMouPath') == null ? 'fields' : _properties.getProperty('dataRecordMouPath')
    var DATA_RECORD_MOU_FIELD_NAME = _properties.getProperty('dataRecordMouFieldName') == null ? 'minutesOfUsage' : _properties.getProperty('dataRecordMouFieldName')
    var DATA_RECORD_BOU_PATH = _properties.getProperty('dataRecordBouPath') == null ? 'fields' : _properties.getProperty('dataRecordBouPath')
    var DATA_RECORD_BOU_FIELD_NAME = _properties.getProperty('dataRecordBouFieldName') == null ? 'ccTotalOctets' : _properties.getProperty('dataRecordBouFieldName')
    var CONFIGURABLE_DATA_RECORD_HEADER_PATH = _properties.getProperty('headerKeyCategoryPath') == null ? '_categories' : _properties.getProperty('headerKeyCategoryPath')

    print('_aggregate: ' + _aggregate);
    var subAggr = _aggregate.get('nestedRecord')
    print('subAggr: ' + subAggr);

    var walker = new AvroWalker(_value)

    var headersObjArray = new RecordHeaders(_headers);
    if (HeaderHelper.getHeaderValueByKey(headersObjArray, CONFIGURABLE_DATA_RECORD_HEADER_PATH) != null && HeaderHelper.getHeaderValueByKey(headersObjArray, DATA_RECORD_COUNT_FIELD_NAME) != null) {
        var subscriberIdentifierFieldPath = walker.traverse(CONFIGURABLE_DATA_RECORD_FIELD_PATH).get()
        var souPath = walker.traverse(DATA_RECORD_SOU_PATH).get()
        var mouPath = walker.traverse(DATA_RECORD_MOU_PATH).get()
        var bouPath = walker.traverse(DATA_RECORD_BOU_PATH).get()
        count = Long.parseLong(getHeaders(_properties, _headers, DATA_RECORD_COUNT_FIELD_NAME))
        if (subscriberIdentifierFieldPath instanceof HashMap) {
            if (!subscriberIdentifierFieldPath.containsKey(new Utf8(CONFIGURABLE_DATA_RECORD_FIELD_NAME))) {
                throw new RuntimeException("field " + CONFIGURABLE_DATA_RECORD_FIELD_NAME + " not presented in the record")
            } else {
                var subscriberIdentifier = subscriberIdentifierFieldPath.get(new Utf8(CONFIGURABLE_DATA_RECORD_FIELD_NAME))
                var sou = calculateOrMapLongField(souPath, new Utf8(DATA_RECORD_SOU_FIELD_NAME), _value, 'souFieldName')
                var mou = calculateOrMapLongField(mouPath, new Utf8(DATA_RECORD_MOU_FIELD_NAME), _value, 'mouFieldName')
                var bou = calculateOrMapLongField(bouPath, new Utf8(DATA_RECORD_BOU_FIELD_NAME), _value)
            }
        }
        if (subscriberIdentifierFieldPath instanceof GenericRecord) {
            var subscriberIdentifier = subscriberIdentifierFieldPath.get(new String(CONFIGURABLE_DATA_RECORD_FIELD_NAME))
            var sou = calculateOrMapLongField(souPath, new String(DATA_RECORD_SOU_FIELD_NAME), _value, 'souFieldName')
            var mou = calculateOrMapLongField(mouPath, new String(DATA_RECORD_MOU_FIELD_NAME), _value, 'mouFieldName')
            var bou = calculateOrMapLongField(bouPath, new String(DATA_RECORD_BOU_FIELD_NAME), _value)
        }
    } else {
        var countPath = walker.traverse(AUDIT_RECORD_COUNT_PATH).get()
        var subscriberIdentifierFieldPath = walker.traverse(AUDIT_RECORD_SUBSCRIBER_IDENTIFIER_PATH).get()
        var souPath = walker.traverse(AUDIT_RECORD_SOU_PATH).get()
        var mouPath = walker.traverse(AUDIT_RECORD_MOU_PATH).get()
        var bouPath = walker.traverse(AUDIT_RECORD_BOU_PATH).get()
        count = Long.parseLong(countPath.get(new Utf8(AUDIT_RECORD_COUNT_FIELD_NAME)))
        if (!subscriberIdentifierFieldPath.containsKey(new Utf8(AUDIT_RECORD_SUBSCRIBER_IDENTIFIER_FIELD_NAME))) {
            throw new RuntimeException("field " + AUDIT_RECORD_SUBSCRIBER_IDENTIFIER_FIELD_NAME + " not presented in the record")
        } else {
            var subscriberIdentifier = subscriberIdentifierFieldPath.get(new Utf8(AUDIT_RECORD_SUBSCRIBER_IDENTIFIER_FIELD_NAME))
        }
        var sou = calculateOrMapLongField(souPath, new Utf8(AUDIT_RECORD_SOU_FIELD_NAME), _value, 'souFieldName')
        var mou = calculateOrMapLongField(mouPath, new Utf8(AUDIT_RECORD_MOU_FIELD_NAME), _value, 'mouFieldName')
        var bou = calculateOrMapLongField(bouPath, new Utf8(AUDIT_RECORD_BOU_FIELD_NAME), _value)
    }

    if (subAggr == null) {
        var schema = _aggregate.getSchema().getField('nestedRecord').schema().getTypes().get(1)
        var GenericData = Java.type('org.apache.avro.generic.GenericData')
        var avro = new GenericData.Record(schema)
        sumOfCounts(avro, count, subscriberIdentifier, sou, mou, bou)
    } else {
        var avro = subAggr
        sumOfCounts(avro, count, subscriberIdentifier, sou, mou, bou)
    }
    _aggregate.put('nestedRecord', avro)
    return _aggregate
}

function defineReporter(_aggregate, _output, _properties) {
    print('Executing reporter: ' + _aggregate);
    var subAggr = _aggregate.get('nestedRecord')
    _output.put('count', subAggr.get('count'))
    _output.put('subscriberIdentifier', subAggr.get('subscriberIdentifier'))
    _output.put('sou', subAggr.get('sou'))
    _output.put('mou', subAggr.get('mou'))
    _output.put('bou', subAggr.get('bou'))
    return _output
}

function calculateOrMapLongField(_map, _fieldName, _value, _fieldType) {
    var pattern = Pattern.compile(CALCULATED_FIELD_WITH_DATE_TIME_FORMAT)
    if (pattern.matcher(new String(_fieldName)).find()) {
        var _field = updateSumForFieldsWithTimeStamp(_value, _fieldName, _fieldType)
    } else {
        var _field = Long.parseLong(_map.get(_fieldName))
    }
    return _field
}


function updateSumForFieldsWithTimeStamp(_recordValue, _field, _fieldType) {
    var walker = new AvroWalker(_recordValue)

    var datetimeFormat = retrieveFields(_field, DATE_TIME_FORMAT_REGEX)[0];
    var fieldsWithOperationSign = retrieveFields(_field, FIELDS_WITH_SIGN_REGEX)[0];

    var splitField = fieldsWithOperationSign.split("-");
    var firstDateTimeField = retrieveFields(splitField[0], FIELD_NAME_REGEX)[0];
    var secondDateTimeField = retrieveFields(splitField[1], FIELD_NAME_REGEX)[0];

    var firstDateTimeValue = walker.traverse(firstDateTimeField).get()
    var secondDateTimeValue = walker.traverse(secondDateTimeField).get()

    var greaterDateTime = replaceHexFromTimeStamp(firstDateTimeValue, datetimeFormat);
    var smallerDateTime = replaceHexFromTimeStamp(secondDateTimeValue, datetimeFormat);
    if (_fieldType.equals('souFieldName')) {
        var timeDifference = ChronoUnit.SECONDS.between(smallerDateTime, greaterDateTime);
    }
    if (_fieldType.equals('mouFieldName')) {
        var timeDifference = ChronoUnit.MINUTES.between(smallerDateTime, greaterDateTime);
    }
    return timeDifference
}

function retrieveFields(searchString, regex) {
    searchString = new String(searchString)
    if (searchString === null || searchString === undefined || searchString.trim() === "") {
        return [];
    }
    var pattern = Pattern.compile(regex);
    var search = searchString.split(",");
    var list = search
        .map(function (x) {
            var matcher = pattern.matcher(x)
            if (matcher.find()) {
                return matcher.group();
            }
            return null;
        })
        .filter(function (x) {
            return x !== null;
        });
    return list;
}

function replaceHexFromTimeStamp(_timeStamp, _format) {
    if (_format.equalsIgnoreCase(ASN1_DATE_TIME_FORMAT)) {
        var parsedDateTime = replaceHexCharacters(_timeStamp);
        return OffsetDateTime.parse(parsedDateTime, DateTimeFormatter.ofPattern(OFFSET_DATE_TIME_FORMAT));
    }
    var datetime;
    try {
        datetime = ZonedDateTime.parse(String, valueOf(_timeStamp), DateTimeFormatter.ofPattern(_format));
    } catch (exception) {
        print('replaceHexFromTimeStamp::: Exception when trying to parse datetime. Attempting again with System Default TimeZone.');
        datetime = ZonedDateTime.parse(
            _timeStamp, DateTimeFormatter.ofPattern(_format).withZone(ZoneId.systemDefault()));
    }
    return datetime.toOffsetDateTime();
}

function replaceHexCharacters(_timeStamp) {
    var dateTime = _timeStamp;
    _timeStamp = new String(_timeStamp)
    if (_timeStamp.contains("2B")) {
        dateTime = _timeStamp.replace("2B", "+");
    }
    if (_timeStamp.contains("2D")) {
        dateTime = _timeStamp.replace("2D", "-");
    }
    return dateTime;
}

function sumOfCounts(_aggregate, _count, _subscriberIdentifier, _sou, _mou, _bou, _categories) {
    _aggregate.put('subscriberIdentifier', _subscriberIdentifier == null ? "null" : _subscriberIdentifier)
    var currentCount = _aggregate.get('count') == null ? 0 : _aggregate.get('count')
    var currentSou = _aggregate.get('sou') == null ? 0 : _aggregate.get('sou')
    var currentMou = _aggregate.get('mou') == null ? 0 : _aggregate.get('mou')
    var currentBou = _aggregate.get('bou') == null ? 0 : _aggregate.get('bou')

    if (_count > 0) {
        _aggregate.put('count', currentCount + _count)
        _aggregate.put('sou', currentSou + _sou)
        _aggregate.put('mou', currentMou + _mou)
        _aggregate.put('bou', currentBou + _bou)
    }
    if (_count < 0) {
        _aggregate.put('count', currentCount + _count)
        _aggregate.put('sou', currentSou - _sou)
        _aggregate.put('mou', currentMou - _mou)
        _aggregate.put('bou', currentBou - _bou)
    }
    if (_count == 0) {
        _aggregate.put('count', currentCount + 0)
        _aggregate.put('sou', currentSou + 0)
        _aggregate.put('mou', currentMou + 0)
        _aggregate.put('bou', currentBou + 0)
    }
    return _aggregate
}

function getHeaders(_properties, _headers, field) {
    var DATA_RECORD_COUNT_FIELD_NAME = _properties.getProperty('dataRecordCountFieldName') == null ? '_categories_count' : _properties.getProperty('dataRecordCountFieldName')

    var resultCategory = ""
    var count = 0;
    var RecordHeaders = Java.type('org.apache.kafka.common.header.internals.RecordHeaders')

    var headersObjArray = new RecordHeaders(_headers);

    for (var i = 0; i < headersObjArray.toArray().length; i++) {
        var currentObj = headersObjArray.toArray()[i];
        if (currentObj.key().equals(field)) {
            var categeories = new String(new Utf8(currentObj.value()))
            var regex = /\[|\]/g;
            var result = categeories.replace(regex, "");
            if (field == DATA_RECORD_COUNT_FIELD_NAME && !isNaN(result)) {
                count = count + parseFloat(result)
            } else {
                if (result != null) {
                    resultCategory = resultCategory + result
                }
            }
        }
    }
    if (!isNaN(resultCategory)) {
        resultCategory = count
    }
    return resultCategory
}
