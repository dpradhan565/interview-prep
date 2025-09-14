function onSplit(_sourceRecord, _splittedRecords) {
    for each (var r in _splittedRecords) {
        var value = r.value();
        value.put("field1", value.get("field1") + "-splitted");
    }
    return _splittedRecords;
}