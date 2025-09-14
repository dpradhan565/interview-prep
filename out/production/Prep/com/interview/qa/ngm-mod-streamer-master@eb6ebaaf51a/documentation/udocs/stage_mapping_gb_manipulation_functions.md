# Mapping GB Manipulation Functions

The GB manipulation functions provide you with the ability to execute built-in functions or your own custom JavaScript functions to produce a specific value that you want to map into the target fields.

## Built-in Function

A built-in function is provided in the product and referenced with `$f_functionName` or `f.functionName` ("`f.`" will be deprecated).

The built-in function is called from a custom JS file as described in the [Using Built-in Function in Mapping](#using-built-in-function-in-mapping) section.

The arguments passed to a built-in function consist of constants (enclosed in single quotes) or Long value. It will not support array or map.
These functions are described in the following built-in function list.

### Available Built-in Functions

| Function             | Parameters                                                            | Description                                                                                       | Example                                                                    | Return Type         
|----------------------|-----------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|-------------
| `bytesToGB`          | Bytes in long, also support String                                    | This function converts the given bytes value to GB.                                               | $f_ bytesToGB(1073741824 or "1073741824")  the output is 1.                | Integer    
| `bytesToGBOverflow`  | Bytes in long, also support String                                    | This function returns an overflow in GB when the input value is converted from bytes to GB.       | $f_ bytesToGBOverflow(1073741824 or "1073741824")  the output is 0.        | Integer
| `gbToBytes`          | GB in long (also support String), Bytes in long (also support String) | This function converts the input GB (argument) to bytes and adds to the bytes input(argument).    | $f_ gbToBytes(1,8)  or $f_ gbToBytes("1","8")  the output is 1073741832.   | Long

### Using Built-in Function from JS Custom Functions

To use a built-in function from your custom JS code, you need to import the built-in Java class as follows:

**Note:** JavaScript does not support function overloading. If there is a need for overloaded built-tin function to be called in the same JS, then one function can be defined to call the different overloaded functions based on parameters.

``` js
function bytesToGBLong(bytes) {
    return result.bytesToGB(bytes)
}
function bytesToGBString(bytes) {
 return result.bytesToGB(bytes)
}
function bytesToGBOverflowLong(bytes) {
    return result.bytesToGBOverflow(bytes)
}
function bytesToGBOverflowString(bytes) {
    return result.bytesToGBOverflow(bytes)
}
function gbToBytesLong(gb,bytes) {
    return result.gbToBytes(gb,bytes)
}
function gbToBytesString(gb,bytes) {
    return result.gbToBytes(gb,bytes)
}
```

### Using Built-in Function in Mapping

**streamer.yaml**

``` yaml
  - stage: Mapping
    config:
      outputSchema: /home/openet/output.avsc
      script: /home/openet/sample.js
      errorTopic: errorTopic
      configs:
      - inputSchemaName: com.avro.mapper.User
        implicitFieldMapping: false
        mappings:
        - source: $f_bytesToGB(long_sample)
          target: bytesToGB_int_output
        - source: $f_bytesToGB(string_sample)
          target: bytesToGB_string_output
        - source: $f_bytesToGBOverflow(long_sample)
          target: bytesToGBOverflow_int_output
        - source: $f_bytesToGBOverflow(string_sample)
          target: bytesToGBOverflow_string_output
        - source: $f_gbToBytes(long_gb,long_byte)
          target: gbToBytes_long_output
        - source: $f_gbToBytes(string_gb,string_byte)
          target: gbToBytes_string_output
        - source: bytesToGBLong(long_sample)
          target: bytesToGB_int_output
        - source: bytesToGBString(string_sample)
          target: bytesToGB_string_output
        - source: bytesToGBOverflowLong(long_sample)
          target: bytesToGBOverflow_int_output
        - source: bytesToGBOverflowString(string_sample)
          target: bytesToGBOverflow_string_output
        - source: gbToBytesLong(long_gb,long_byte)
          target: gbToBytes_long_output
        - source: gbToBytesString(string_gb,string_byte)
          target: gbToBytes_string_output
```

The Streamer yaml file supports built-in functions at source and hook point. The function that starts with "`$f_`" is the built-in Java function.
The function starts with the function name as the custom built-in function invoked by the JavaScript engine.
