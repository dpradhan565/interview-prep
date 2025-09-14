# Mapping Stage

The mapping stage allows for mapping one Avro record to another using a flexible configuration.
The following mapping types are supported:
* **Implicit field mapping**—Automatically maps all the identical fields. You can choose to exclude some fields from the implicit mapping by adding them to the `excludedFields` list. In other words, when the implicit field mapping is set to 'true', the Streamer stage will map all the fields that are not excluded to the same field name in the output schema if the output schema contains that field name. Fields in the excluded list and fields that do not exist in the target schema are ignored. 
    
    **Note:** This feature is not applicable for mapping the header as source and/or header as the target.
* **Explicit field mapping**—Manually map fields by specifying the `source` fields from the input schema, the `target` fields from the output schema and/or a `mappingPredicate`. Following are the few different explicit mappings supported:
    * **Simple field mapping**—Map one source field to one target field. 
    * **Derived field mapping**—A derived field is a new field that is derived from other fields. The following operations are supported:
        * **Subtraction**—Support numeric subtraction and date subtraction. For numeric subtraction, it supports any number of source fields, and the target will contain the result of subtracting all given fields. For date subtraction, only two source fields are supported, the two strings must be in the same date format, and the format to parse a string into date must be provided. The target result will be the amount of milliseconds between the two dates. This could be converted to seconds by using MillisToSecondsFormatter. The given fields must be either all numeric data types or all strings for date subtraction. To use the subtraction operation, separate the source fields with a minus `-` sign. If subtracting dates, add a `|` symbol followed by the date format. 
        * **Addition**—Given any number of source fields, the target will contain the result of adding all the given fields. Fields must be of numeric data types. To use the addition operation, separate the source fields with a plus `+` sign.
        * **Concatenation**—Given any number of source fields, the target will contain the result of concatenating all the given fields. If any of the fields is null, then an empty string will be added to the result target string. To use concatenation operation, each of the source fields must be separated with a plus `+` sign and any separator between fields, if needed, should be surrounded by double quotes `" "`. For example, `+ "," +` to add a comma delimiter. Any character is allowed in between the quotes, even `"+"` plus sign. It is possible to start the concatenation with a string instead of a field, if doing that then the whole source field should be surrounded with single quotes. Check the derived field configuration below for examples.
        * **Substring**—Given one field, plus either only a start index or a start and end index, the target will contain the result of the substring operation. Source field must be of string data type and not null. To use substring operation, add to the end of the field `.substring(startIndex)` or `.substring(startIndex,endIndex)`. This operation can be used with the concatenation as well. For example `.substring(25) + " " + .substring(4,23)` will evaluate the two substrings expressions and concatenate them with a space in the middle. Any number of substring operations may be concatenated.
    * **Conditional field mapping**—Given a priority list of the source fields, populate the target field with the first non-null value. If all fields selected are null, then the target is null. All fields must be optional or of union type. To use conditional field mapping, separate the source fields with a colon `:` symbol. 
      
      **Note:** This feature is not applicable for mapping header as the source and/or header as the target.
      
    * **Constant field mapping**—Given a source field, populate the target field with a constant static value. To use constant field mapping, you must declare the static value in the 'source' field with a double quote, then a single quote, and close it off with single quote, then double quote. For example, `"''"`.
    * **Custom function field mapping**—Given a source field, populate the target field with the result of a custom Javascript function. The arguments passed to the function may be record fields, constants (enclosed in single quotes) or the result of a derived field mapping (explained above). For example, `myCustomFunction('someConstant', field1.nestedField1)`.
    * **Built-in function field mapping**—Given a source field, populate the target field with the result of a built-in Java function. The arguments passed to the function may be record fields, constants (enclosed in single quotes) or the result of a derived field mapping (explained above). Built-in functions statements begin with "`$f_`" or "`f.`" ("`f.`" will be deprecated). For example, `$f_strLPad(field1.nestedField1, 'someConstant', '10')`.
    
**Note:** The source fields and target fields must be of the same data type. For example, if the source fields are double data type, the target field must also be a double data type. This applies to all mapping types.

## Header As Source/Target
* When using header as source, there will be no alteration on header. However, if all paths involved in source come from header, then only string concatenation will be applied since header value is String
* While for header as target, if the target doesn't exist then streamer will create new entry else streamer will replace the value given the same key. It is possible to use header and record field in one source for operation such as: string concat, date substraction, math addition/substration operation.
* To use a header entry in mapping, simply put '$h_' as the header entry prefix, i.e.: $h_defaultTimezone

### Example of Header as Source
**Input:**
```
header: {"_categories": "MAP001,NO_REQUEST_TYPE", "defaultTimezone": "GMT", "defaultNumberA": "100", "defaultNumberB": "200"}
record: {"subscriberId" : "12345subsId", "timezone": null}
```

**Mapping:**
```
mappings:
  - source: $h__categories + " " + subscriberId
    target: subscriberId
  - source: $h_defaultTimezone
    target: timezone
  - source: $h_defaultNumberA + $h_defaultNumberB
    target: total
```

**Output:**
```
record: {"subscriberId": "MAP001 12345subsId","timezone":"GMT", "total": "100200"}
```

### Example of Header as Target

**Input:**
```
header: {"_categories": "MAP001,NO_REQUEST_TYPE"}
```

**Mapping:**
```
mappings:
  - source: field.timezone
    target: $h_timezone
  - source: category
    target: $h__categories
```

**Output:**
```
header: {"_categories": "MAP001,NO_REQUEST_NUMBER,INITIAL_REQUEST","timezone":"EST"}
```

## Target Formatter

If a `formatter` is configured, it will format, that is do some kind of conversion to the value just before assigning it to the target field. It will either format the result of a calculation in a derived mapping or simply format the source field if it is a simple mapping.
* **DateTimestampFormatter**—transform ISO dates to timestamp. Use this in conjunction with simple mapping. For example, you have a date field as a string in the ISO format and you want the target field to contain the UNIX EPOCH timestamp.
* **MillisToSecondsFormatter**—converts milliseconds to seconds. Use this if you want to convert the target field value from milliseconds to seconds. For example, you are subtracting two dates where the default result of this operation is milliseconds but you want the target field in seconds instead. 
* **DateFormatter**—transforms ISO dates from one format to other. Use this in conjunction with simple mapping. For example, you have a date field as a string with specified ISO format and you want the target field with a different ISO date format. The source/target date format must be parsable. The default value in the source date if not provided: Timezone = UTC, Year = Current year, Month of year = January, Day of month = 1st, Hour of day = 0, Minute of hour = 0, Second of minute = 0

**Note:** Only one formatter is supported per mapping.

## Error Handling

* If unable to map a record successfully, the record will be sent to the error topic and an error message will be logged.

**Note:** Configuring the error topic is highly recommended, otherwise the error records will be lost.

## Mapping Predicate

`mappingPredicate` can be of any valid inline expression that evaluates to either 'true' or 'false' and the expressions can reference any field from the source record.

`mappingPredicate` allows inline expressions to check the values from a list. The following syntax is used for a list in `mappingPredicate`:
* mappingPredicate: new Array('08121212', '08131313', '08141414','08151515').indexOf(contact.phone) != -1 
* mappingPredicate: new Array(2,4).indexOf(address.size()) != -1

For an example configuration, see [Mapping Predicate with Example List](#mapping-predicate-example-list).

`mappingPredicate` allows the use of regular expression. The following syntax is used for regular expression in `mappingPredicate`:

* ```mappingPredicate: new RegExp(regex_expression).test(field_or_literal_to_match_against_the_regex)```

For example, ```mappingPredicate: new RegExp("[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}").test(ipv4.address)```

**Note:** The "." dots included in the above syntax is not considered as literal in `mappingPredicate` when there is a value preceded by a dot. 
For example, ```: mappingPredicate: "2.0+1+3"``` will be translated as "2.get(0)+1+3,". The dot example is treated as an inner field.

For `mappingPredicate` that contains ```mappingPredicate: new RegExp("[0-9]{1,3}\.[0-9]{1,3}").test(field-name)```, where there is "\[" a bracket or some other special characters after the dot, it is not treated as an inner field but is considered as a dot.

For an example configuration, see [Mapping Predicate with Regular Expression](#mapping-predicate-with-regular-expression).

The order of the mapping predicate is important as there can be more than one predicate for the same target and all predicates are evaluated where the last match is retained.

If no predicate is satisfied and if there is no unconditional mapping specified for the target field, the target field will not be changed. In this case, the output schema must support null values for the target field.

### Grouping Field Mapping

Use the Mapping Predicate and Groups to allow for filtering of the mappings where the group were already mapped. This is useful when there are multiple mappings for the same target field and you want to map only one of them. Use the following syntax to group the mappings:

```yaml
- source: address[0]
  mappingPredicate: "address.size() > 1 && address[0].contains('St.')"
  groups: "A, Street"         ## [1] It will be executed if predicate matches
  target: address.name
- source: address[0]
  mappingPredicate: "address.size() > 1 && address[0].contains('Av.')"
  groups: "A, Avenue"         ## [2] It will be executed if [1] does not match and predicate matches
  target: address.name
- source: "'N/A'"
  groups: "A, Street, Avenue" ## [3] It will be executed if [1] and [2] do not match
  target: address.name
- source: "'Street'"
  target: address.type
  groups: "Avenue, Type"      ## [4] It will be executed if [2] and [3] do not match
- source: "'Avenue'"
  target: address.type
  groups: "Street, Type"      ## [5] It will be executed if [1], [3] and [4] do not match     
- source: "'N/A'"
  groups: "Type"              ## [6] It will be executed if [4] and [5] do not match
  target: address.type
```

Before applying the mapping, the groups are evaluated and if any of the defined groups have already been found in the previous evaluated mapping, the current one will be skipped. 
If the field mapping is applied, all the defined groups are added to the context evaluated set. If any group exists on the context evaluated groups set, the mapping is skipped. 

## Support for Functions in Streamer

For more information, see [Mapping Functions](stage_mapping_functions.md).

## Support for Time Manipulation Functions in Streamer

For more information, see [Mapping Time Manipulation Functions](stage_mapping_time_manipulation_functions.md).

## Support for GB Manipulation Functions in Streamer

For more information, see [Mapping GB Manipulation Functions](stage_mapping_gb_manipulation_functions.md).

## Configuration Examples

### Simple Mapping Example

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
    - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
    - stage: Mapping
      config:
          outputSchema: /home/openet/output.avsc
          errorTopic: errorTopic
          configs:
              - inputSchemaName: input.full.schema.name
                implicitFieldMapping: true
                excludedFields:
                    - age
                    - balance
                mappings:
                    - source: contact.email
                      target: contactInfo.emailAddress
                    - source: contact.phone
                      target: contactInfo.phoneNumber
                    - source: address[0]
                      target: address.streetName
                    - source: address[1]
                      target: address.city
                    - source: firstName
                      target: person['firstName']
                    - source: lastName
                      target: person['lastName']
        
              - inputSchemaName: another.input.full.schema.name
                implicitFieldMapping: true
                mappings:
                    - source: date
                      target: timestamp
                      formatter: DateTimestampFormatter
              
              - inputSchemaName: dateformatter.input.full.schema.name
                implicitFieldMapping: true
                mappings:
                    - source: date
                      sourceFormat: yyyy-MM-dd
                      target: targetDate
                      targetFormat: yyyyMMddTHHmmss
                      formatter: DateFormatter
```

### Mapping Predicate Example

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
    - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
    - stage: Mapping
      config:
          outputSchema: /home/openet/output.avsc
          errorTopic: errorTopic
          configs:
              - inputSchemaName: input.full.schema.name
                implicitFieldMapping: false
                mappings:
                    - mappingPredicate: "contact.email.length() > 3 && contact.email.length() < 10"
                      source: contact.email
                      target: contactInfo.emailAddress
                    - mappingPredicate: "contact.phone.indexOf('34') !== -1 "
                      source: contact.phone
                      target: contactInfo.phoneNumber
                    - source: address[0]
                      target: address.streetName
                    - mappingPredicate: "address.size() > 1"
                      source: address[1]
                      target: address.city
                    - source: firstName
                      target: person['firstName']
                    - mappingPredicate: "firstName == Robert"
                      source: someOtherName
                      target: person['firstName']
                    - source: lastName
                      target: person['lastName']
```

### Mapping Predicate with Example List

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics:
  - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
stateDir: /tmp/kafka-streams
stages: Mapping
mapping:
  outputSchema: /home/openet/output.avsc
  errorTopic: error-topic
  configs:
    - inputSchemaName: com.avro.mapper.User
      implicitFieldMapping: false
      excludedFields: null
      mappings:
        - mappingPredicate: contact.email.length() > 3 && contact.email.indexOf('@') != -1
          source: contact.email
          target: contactInfo.emailAddress
        - mappingPredicate: new Array('08121212', '08131313', '08141414','08151515').indexOf(contact.phone) != -1
          source: contact.phone
          target: contactInfo.phoneNumber
        - mappingPredicate: firstName != 'someName'
          source: firstName
          target: person['firstName']
        - mappingPredicate: lastName.length() != 0
          source: lastName
          target: person['lastName']
        - mappingPredicate: address.size() > 1
          source: address[0]
          target: address.streetName
        - source: address[1]
          target: address.city
        - mappingPredicate: new Array(2,4).indexOf(address.size()) != -1
          source: "'someCityName'"
          target: address.city
```

### Mapping Predicate with Regular Expression

**streamer.yaml**

``` yaml

bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics:
  - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
stateDir: /tmp/kafka-streams
stages: Mapping
mapping:
  outputSchema: /home/openet/output.avsc
  errorTopic: error-topic
  configs:
    - inputSchemaName: com.avro.mapper.User
      implicitFieldMapping: false
      excludedFields: null
      mappings:
        - mappingPredicate: contact.email.length() > 3 && contact.email.indexOf('@') != -1
          source: contact.email
          target: contactInfo.emailAddress
        - mappingPredicate: new Array('08121212', '08131313', '08141414','08151515').indexOf(contact.phone) != -1
          source: contact.phone
          target: contactInfo.phoneNumber
        - mappingPredicate: firstName != 'someName'
          source: firstName
          target: person['firstName']
        - mappingPredicate: lastName.length() != 0
          source: lastName
          target: person['lastName']
        - mappingPredicate: address.size() > 1
          source: address[0]
          target: address.streetName
        - source: address[1]
          target: address.city
        - mappingPredicate: new Array(2,4).indexOf(address.size()) != -1
          source: "'someCityName'"
          target: address.city
        - mappingPredicate: new RegExp("[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}").test(ipv4.address)
          source: ipv4.address
          target: ipv4Address.address

```

### Derived and Conditional Fields Example

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics:
    - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
    - stage: Mapping
      config:
          outputSchema: /home/openet/output.avsc
          errorTopic: error-topic
          configs:
              - inputSchemaName: com.avro.mapper.Test
                implicitFieldMapping: false
                mappings:
                    - source: service['endDate'] - service['startDate'] | yyyy-MM-dd
                      target: totalSeconds
                      formatter: MillisToSecondsFormatter
                    - source: person.firstName + " " + person.lastName
                      target: contactInfo.fullName
                    - source: contact.countryPrefix + "" + contact.number
                      target: contactInfo.phoneNumber
                    - source: contact.email.name + "." + contact.email.surname + "@" + contact.email.domain
                      target: contactInfo.emailAddress
                    - source: person.address[0] + " " + person.address[1] + "," + person.address[2]
                      target: contactInfo.address
                    - source: order.items[0] + order.items[1] + order.items[2] + order.items[3]
                      target: orderTotal
                    - source: address[0].substring(4,23)
                      target: address.streetName
                    - source: address[0].substring(25)
                      target: address.city
                    - source: address[0].substring(25) + " " + address[0].substring(4,23) + ", Phone Number: " + contact.number
                      target: addressAndNumber 
                    - source: '"+353" + contact.number.substring(1)'
                      target: numberWithCountryPrefix 
                    - source: IMSI:alternativeIMSIA:alternativeIMSIB
                      target: IMSI
                    - source: $h_timezone
                      target: call.timezone
                    - source: $h__categories
                      target: currentCat
                    - source: $h_headerEmails + "," + contact.email + ",test@address.com"
                      target: $h_headerEmails
                    - source: IMSI:id + $h_defaultImsi.substring(5)
                      target: imsiHeader
                    - source: $h_headerDate - date | yyyy-MM-dd'T'HH:mm:ss.SSS
                      target: contact.durationInMillis
                      formatter: MillisToSecondsFormatter
                    - source: imsi + " " + subscriberId
                      target: $h_imsiSubsId
                    - source: $h_defaultTimeformat + $h_defaultTimezone
                      target: timestampFormat

```

**Note:** The date format must follow the formatting and parsing patterns in the [Class DateTimeFormatter Java documentation](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html).

 For example:
 * `yyyy-MM-dd`—to parse a String such as "2022-07-22"
 * `dd/MM/yyyy`—to parse a String such as "22/07/2022"
 * `yyyy-MM-dd'T'HH:mm:ss`—to parse a String such as "2022-07-22T15:49:30"
 * `yyyy-MM-dd'T'HH:mm:ss.SSSz'['VV']'`—to parse a String such as "2022-07-20T11:11:01.000+01:00[Europe/London]",
 * `yyyy-MM-dd'T'HH:mm:ss''VV''`—to parse String such as "2022-07-22T15:49:30'Z'",
 * `yyyy-MM-dd'T'HH:mm:ssVV`—to parse a String such as "2022-07-22T15:49:30Z",
 * `HH:mm:ss`—to parse a String such as "15:49:30"
 * `HH:mm`—to parse a String such as "15:49"

### Constant Value Example

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics:
  - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
    - stage: Mapping
      config:
          outputSchema: /home/openet/output.avsc
          errorTopic: error-topic
          configs:
              - inputSchemaName: com.avro.mapper.User
                implicitFieldMapping: false
                excludedFields: null
                mappings:
                  - source: "'blank@blank.com'"
                    target: contactInfo.emailAddress
                  - source: "'999'"
                    target: contactInfo.phoneNumber
                  - source: "'firstName'"
                    target: person['firstName']
                  - source: "'last' Name'"
                    target: person['lastName']
                  - source: "''"
                    target: address.streetName
                  - source: "' '"
                    target: address.city
```

### Mapping Stage Categorization Example

The following section illustrates the `successCategory` and `errorCategory` configuration examples.

**Note:** `config/errorCategory` and `config/successCategory` are optional fields. Categorization will only be performed based on the categories you configure. 

The following fields are added in the header as a part of the categorization.

```
{
"_processedStageID: "app_id"+ "alias",
"_categories": [ET4000,VT2000],
"_categories_count": 1,0,-1 (default:1)
}
```

The `_processedStageID` header is added with the current "app_id + alias" if Mapping fails and is removed when the record is successfully mapped during reprocessing.

``` yaml
bootstrapServers: odf-cluster-kafka-bootstrap:9092
schemaRegistryUrl: http://odf-cluster-schema-registry:8081
appId: ngmstreamermapping
inputTopics: [streams-input]
outputTopic: streams-output
numStreamThreads: 1
topology:
  - stage: Mapping
    alias: mapping-123
    config:
      outputSchema: /home/openet/streamer-resources/output.avsc
      errorTopic: streams-error
      errorCategory: EC04
      successCategory: SC04
      configs:
      - inputSchemaName: com.example.users.sourceValue
        implicitFieldMapping: true
        mappings:
            - source: subscriberId
              target: mappedSubscriberId
            - source: is_roaming
              target: mappedIs_roaming
            - source: status
              target: mappedStatus
            - source: offerName
              target: mappedOfferName
            - source: active
              target: mappedActive
            - source: date
              sourceFormat: yyyy/MM/dd
              target: targetDate
              targetFormat: yyyy-MM-dd'T'HH:mm:ss
              formatter: DateFormatter
```

**topic:streams-output**

In the following record, `successCategory:SC04` is added to a record that is successfully mapped. 

``` bash
Headers: _origin=mapping.csv,_origin-type=sftpfilestreamsource,_categories=SC04,_categories_count=1
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":1000}}
Value: {"mappedSubscriberId": 1000, "mappedIs_roaming": true, "mappedStatus": "ACTIVE", "mappedOfferName": "OFFER_1", "mappedActive": "YES"}

```

**topic:streams-error**

In the following record, `errorCategory:EC04` is added as a record moved to the `errorTopic` due to an invalid `sourceFormat` of the date field.

``` bash
Headers: _origin=mappingError1.csv,_origin-type=sftpfilestreamsource,_categories=EC04,_categories_count=1,_processedStageID=ngmstreamermappingmapping-123
Key: {"schema":{"type":"struct","fields":[{"type":"int32","optional":true,"field":"subscriberId"}],"optional":true,"name":"com.example.users.sourceKey"},"payload":{"subscriberId":1004}}
Value: {"subscriberId": {"int": 1004}, "offerId": {"int": 2007}, "is_roaming": {"boolean": true}, "status": {"string": "ACTIVE"}, "offerName": {"string": "OFFER_1"}, "active": {"string": "YES"}, "date": {"string": "2022:07:16"}, "_line": {"string": "1004,2007,true,ACTIVE,OFFER_1,YES,2022:07:16"}, "_error": null}
```

## Configuring Forwarding to a Stage or to a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced to support:
* sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or
* sending the records to a specific stage downstream and skip stages in between.

`successDestination` is the topic or the stage that the records will be forwarded after the logic for this stage is completed.
`errorDestination` is the topic or the stage to forward the error records.

The syntax for forwarding to a stage is `$s_` followed by the alias of the stage that the records will be forwarded to.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Mapping
    config:
      successDestination: $s_route.2
      errorDestination: $s_map.2
      errorTopic: error-topic
      outputSchema: /home/openet/output.avsc
      configs:
        - inputSchemaName: com.test.streamer.supportstreamer
          implicitFieldMapping: true
          mappings:
            - source: country
              target: location
    alias: map.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="ireland"
          destination: streams-route
      defaultDestination: streams-route-default
      errorTopic: streams-route-error
      mode: ROUTE
    alias: route.1
  - stage: Route
    config:
      descriptors:
        - predicate: country=="unitedstates"
          destination: streams-route-2
      defaultDestination: streams-route-default-2
      errorTopic: streams-route-error-2
      mode: ROUTE
    alias: route.2
  - stage: Mapping
    config:
      successDestination: streams-mapping-output
      errorDestination: streams-mapping-error-2
      errorTopic: error-topic-2
      outputSchema: /home/openet/output.avsc
      configs:
        - inputSchemaName: com.test.streamer.supportstreamer
          implicitFieldMapping: true
          mappings:
            - source: country
              target: location
    alias: map.2
```

In this example,
* the records that are successfully processed by `map.1` stage will be sent directly to `route.2` stage, `route.1` will be skipped.
* the error records will be sent directly to `map.2` stage, `route.1` and `route.2` will be skipped.
* the records that are successfully processed by `map.2` stage will be sent directly to the streams-mapping-output topic.
* the error records will be sent directly to the streams-mapping-error-2 topic.
* `errorDestination` takes precedence over `errorTopic`. If both are configured, `errorTopic` is ignored.

## Explicit Mapping of Array or Map Types Example

**streamer.yaml**

``` yaml
topology:
  - stage: Mapping
    config:
      outputSchema: /home/openet/schemas/output.avsc
      errorTopic: streams-error
      configs:
      - inputSchemaName: com.avro.mapper.Test
        implicitFieldMapping: false
        excludedFields: null
        mappings:
        - source: ids
          target: amdocsIds
```

In this example, the `ids` and `amdocsIds` fields are of Array type.

**Note:** For the above explicit mapping example, 
* You cannot map the Array type to a Map type and vice versa. The Item type must also match.
* If you try to map the Array type to a Map type or vice versa, Streamer will throw an exception error where the records will go to the error topic.
* The `ids` and `amdocsIds` fields can be configured as Map type.