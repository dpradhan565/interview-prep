function onMapping(_originalRecord, _outputSchema) {

    var GenericRecordBuilder = Java.type("org.apache.avro.generic.GenericRecordBuilder")
    var HashMap = Java.type("java.util.HashMap")
    var Long = Java.type("java.lang.Long")

    var person = new HashMap();
    person.put("firstName", _originalRecord.value().get("firstName"))
    person.put("lastName", _originalRecord.value().get("lastName"))

    var contactInfo = new GenericRecordBuilder(_outputSchema.getField("contactInfo").schema())
        .set("emailAddress", _originalRecord.value().get("contact").get("email"))
        .set("workPhoneNumber", _originalRecord.value().get("contact").get("phone").get("work"))
        .set("personalPhoneNumber", _originalRecord.value().get("contact").get("phone").get("personal"))
        .build();
    var address = new GenericRecordBuilder(_outputSchema.getField("address").schema())
        .set("streetName", _originalRecord.value().get("contact").get("address").get(0))
        .set("city", _originalRecord.value().get("contact").get("address").get(1))
        .build();
    var mappedRecord = new GenericRecordBuilder(_outputSchema)
        .set("person", person)
        .set("contactInfo", contactInfo)
        .set("address", address)
        .set("timestamp", Long.parseLong("1380480379123"))
        .build();

    print("The mappedRecord is");
    print(mappedRecord);
    return mappedRecord;
}
