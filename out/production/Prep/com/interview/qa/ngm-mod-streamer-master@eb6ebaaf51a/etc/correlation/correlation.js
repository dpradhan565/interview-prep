function onCorrelation(_key, _value, _properties, _headers) {
    print("\n=================================\n" + 
          "======  AFTER CORRELATION  ======\n" + 
          "=================================\n" + 
          "KEY:               " + _key + '\n' +
          "VALUE SCHEMA NAME: " + _value.getSchema().getName() + '\n' +
          "VALUE SCHEMA:      " + _value.getSchema() + '\n' +
          "VALUE:             " + _value + '\n' +
          "PROPERTIES:        " + _properties + '\n' +
          "HEADERS:           " + _headers + "\n");
    return _value;
}