# Validation Stage

The validation stage allows you to validate records coming from the input stream based on either rule-based validation or the `onValidate` hook point provided in the configuration.

## Action

An action to be performed on records validated by the rules or hook point is defined in the `action` configuration.

If 'KEEP' is configured, the validation stage ingests the records regardless of the validation result.

If 'DROP' is configured, the validation stage filters out or drops the records that failed validation only.

The default action is 'KEEP' if no action is set in the configuration.

## Hook Point Validation

The `onValidate` hook point allows you to perform additional validation and override the result derived from the set of rules and predicate. It is an optional field.
The headers are passed to the hook point script to allow you to add the result to the header if required.

An example JavaScript `onValidate` function when invoked performs the validation and returns the Boolean result.

``` javascript
function onValidate(_key, _value , _headers) {
    validationPredicate = _value.get('columnA') == 'A'
    return validationPredicate  //boolean value returned.
}
```

### Configuration Example

The sample configuration is as follows.

``` yaml
bootstrapServers: localhost:9092
schemaRegistryUrl: http://localhost:8081
inputTopics:
    - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
- stage: Validation
  config:
      successDestination: $s_SuccessStage
      errorDestination: $s_ErrorStage
      script: /home/openet/validate.js
      action: KEEP
```

!!! note
    When you configure Hook Point validation and Rules-based validation at the same time under the Validation stage, only Hook Point validation takes place.

## Rule-based Validation

The following are the supported validation rules:

| Rule               | Configuration                                                            | Description
|--------------------|--------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
| Required           | required                                                                 | Field must be present in the record and have a non-null or non-empty value.
| Regular Expression | regexp                                                                   | Field value must match the configured regular expressions.
| Range              | gt, lt                                                                   | Field value must be greater than or/and less than the configured value.
| Min Max Length     | minLength, maxLength                                                     | Field value must at least or/and at most have the configured length.
| Exact Length       | exactLength                                                              | Field value must have the exact configured length.
| DateTime Format    | dateTimeFormat                                                           | Field value must match the configured date time format.
| Allowed Values     | allowedValues                                                            | Field value must match one of the configured values.
| Drools Expression  | droolsExpresison                                                         | Evaluate the given expression as it is. This expression can utilize any built-in `RecordFact` function or Java function. The field name or static String must be blocked using the escape double quote, `(\")` for Drools to be able to treat it as String. For more details on the Drools or Java function invocation, see [Drools Documentation](https://docs.jboss.org/drools/release/7.73.0.Final/drools-docs/html_single/#).
| Starts With        | startsWith                                                               | Field value must start with the configured values.
| Ends With          | endsWith                                                                 | Field value must end with the configured values.
| Date Range         | dateTimeFormat, dateAfter, dateBefore, dateAfterOffset, dateBeforeOffset | Field value must be after or/and before the configured date. The field value must be parsable by `dateTimeFormat`, else it will be treated as validation failure. The following default value is used if not provided: Timezone = UTC, Year = Current year, Month of year = January, Day of month = 1st, Hour of day = 0, Minute of hour = 0, Second of minute = 0. Use the built-in function, `$f_getCurrentFormattedDateTime('yyyy-MM-dd HH:mm:ss zzzz')` to get the current system time for `dateAfter` and `dateBefore`.

For each validation rule, you can optionally configure `categories` that adds the defined String value into the record headers, `_categories` when validation fails.

In addition, multiple rules are supported in a single validation stage.

The record is validated when all rules have passed. If one of the rules fails, the validation will mark as failed.

### Cross field/header Support

Some validation configurations support multiple value type: constant value, field name, and header name. The supported configuration list is shown as follows:

*   regexp

*   gt

*   lt

*   minLength

*   maxLength

*   exactLength

*   dateTimeFormat

*   allowedValues

*   startsWith

*   endsWith

*   dateAfter

*   dateBefore

Use a prefix in the validation value to indicate it belongs to which type:

*   field name—starts with "$v_".

*   header name—starts with "$h_".

*   function name—starts with "$f_".

*   constant—no prefix as the above or single-quoted.

If the configured field or header does not exist in the record, a null value will be taken. If validation cannot proceed with a null value, the record is marked as invalid and a category will be added.

For example, the following sample record and sample validation configuration will perform `startWith` validation on the field, `country_name` with regex value in the field, `country_regex` which is "^[a-zA-Z]+$".

```json
{
  "subscriber_id": "0001",
  "country_name": "Germany",
  "country_startWith": "Ger"
}
```

```yaml
...
rules:
- label: rule.0
  fields: [country_name]
  startWith: $v_country_startWith
  category: VT100001
```

### Escape Prefix

If you want to perform a start with validation using a constant value that begins with a prefix, you have to single quote it.

**Note:** This will break backward compatibility from ANDF version 23.06.

```yaml
...
rules:
- label: rule.0
  fields: [word_today]
  startWith: "'$v_abc'"
  category: VT100001
```

```json
{
  "subscriber_id": "0001",
  "word_today": "$v_abcdefg"
}
```

### Available Built-In Functions Support in Drools Expression Rule

| Function Name               | Parameter         | Description
|-----------------------------|-------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
| getField	                | N/A               | Returns the value of each field in the fields configuration. This function requires "fields" to be used in the rule configuration.
| getField	                | fieldName         | Returns the value of a given `fieldName`.
| startsWith                  | fieldName, prefix | Gets the value of a given `fieldName` and check if the value starts with the provided `prefix` parameter.
| endsWith                    | fieldName, suffix | Gets the value of a given `fieldName` and check if the value ends with the provided `suffix` parameter.
| getCurrentFormattedDateTime | dateTimeFormat    | Gets the current system datetime formatted according to `dateTimeFormat` value. This function is only supported for the `dateRange` rule. For example, dateTimeFormat is `yyyy-MM-dd HH:mm:ss zzzz`.

### Configuration Example

The sample configuration is as follows.

``` yaml
bootstrapServers: localhost:9092
schemaRegistryUrl: http://localhost:8081
inputTopics:
    - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
- stage: Validation
  config:
      successDestination: $s_SuccessStage
      errorDestination: $s_ErrorStage
      rules:
      -  label: rule.0
         required: [id,first_name,last_name,email,gender,ip_address,last_login,account_balance]
         category: "REQ100001"
      -  label: rule.1
         fields: [first_name,last_name]
         regexp: "^[a-zA-Z]+$"
         category: "VT100001"
      -  label: rule.2
         fields: [gender]
         allowedValues: [M,F]
         category: "VT100002"
      -  label: rule.3
         fields: [account_balance]
         gt: 0
         lt: 20
         category: "VT100003"
      -  label: rule.5
         fields: [start_date]
         dateTimeFormat: "yyyyMMddHHmmss"
         category: "VT100004"
      -  label: rule.6
         fields: [desc]
         minLength: 2
         maxLength: 6
      -  label: rule.7
         fields: [eircode]
         exactLength: 4
      -  label: rule.8
      	 category: "DE001"
      	 droolsExpression: "getField(\"f1\") != null && getField(\"f1\").startsWith(\"Amdocs\") && getField(\"f2\") != null && getField(\"f2\").endsWith(\"Network\")"
      -  label: rule.9
      	 fields: [f1, f2]
      	 category: "DE002"
      	 droolsExpression: "!(getField() != null && getField().startsWith(getField(\"referenceField\")) && getField(\"f2\") != null && getField(\"f2\").endsWith(\"Network\"))"
      -  label: rule.10
      	 fields: [f1, f2]
      	 category: "DE003"
      	 droolsExpression: "(getField(\"f1\") != null && getField(\"f1\").startsWith(getField(\"referenceField\")) && getField(\"f1\").endsWith(\"K8s\")) && getField(\"f2\") != null && getField(\"f2\").endsWith(\"Network\") && !getField().equals(\"\") && Boolean.parseBoolean(getField(\"referenceBoolString\")))"
      -  label: rule.11
      	 fields: [f1, f2]
      	 category: "SW003"
      	 startsWith: "Amdocs"
      	 endsWith: "Network"
      -  label: rule.12
      	 category: "DE005"
      	 droolsExpression: "!startsWith(getField(\"f1\"), getField(\"referenceStart\")) || !endsWith(getField(\"f2\"), \"Network\")"
      -	 label: rule.13
      	 fields: [f1, f2]
      	 category: "DE006"
      	 droolsExpression: "!(startsWith(getField(), getField(\"referenceStart\")) && endsWith(getField(\"f2\"), \"Network\"))"
      -  labels: rule.14
         fields : [offer_date]
         category: "D100001"
         dateTimeFormat: "yyyy-MM-dd HH:mm:ss zzzz"
         dateAfter: "2023-06-01 10:30:00 Europe/Dublin"
         dateBefore: "2023-06-08 10:30:00 America/Los_Angeles"
         dateAfterOffset: "2h"
         dateBeforeOffset: "-90m"
      -  label: rule.15
         fields: [$h__categories]
         category: "H000001"
         minLength: 6
         maxLength: 9
      -  labels: rule.16
         fields : [offer_date]
         category: "D100001"
         dateTimeFormat: "yyyy-MM-dd HH:mm:ss zzzz"
         dateAfter: "$f_getCurrentFormattedDateTime('yyyy-MM-dd HH:mm:ss zzzz')"
         dateAfterOffset: "-2h"
      action: KEEP
```

!!! note
    A record's header can be specified in **config/rules[i]/fields** by using the dollar-sign symbol, `$` as a prefix. For example, `$_categories` in rule.15.

!!! note
    Category is not updated immediately after processing each rule. Drools will update the category when all rules are processed.

## Validation Predicates

Validation predicate is a Boolean expression using AND, OR, NOT operators on a subset of rules. It allow you to override the default validation logic.

For each validation predicate, you can optionally configure `categories` that add the defined String value into the record headers, `_categories` when validation predicate fails.

Multiple predicates can be configured in a single validation stage. Validation predicates are evaluated using the order defined and the category of the failed predicates are added to the `_categories` header in sequence.

### Configuration Example

The sample configuration is as follows.

``` yaml
bootstrapServers: odf-cluster-kafka-bootstrap:9092
schemaRegistryUrl: http://odf-cluster-schema-registry:8081
inputTopics:
    - streams-input
outputTopic: streams-output
appId: ngm_streamer_APP
topology:
  - stage: Validation
    config:
       successDestination: $s_SuccessStage
       errorDestination: $s_ErrorStage
       rules:
          -  label:  "rule.0"
             fields: [RecordType]
             regexp: "^[a-zA-Z]+$"
             category: "VV00000"
          -  label:  "rule.1"
             fields: [ServiceType]
             allowedValues: [VOICE,DATA]
             category: "VV11111"
          -  label:  "rule.2"
             fields: [CustomerType]
             exactLength: 8
             category: "VV22222"
       validationPredicates:
          - label: "validationPredicate.0"
            predicate: "rule.0 && rule.1"
            category: "VVPP00"
          - label: "validationPredicate.1"
            predicate: "rule.0 || rule.1"
            category: "VVPP11"
          - label: "validationPredicate.2"
            predicate: "!rule.0"
            category: "VVPP22"
          - label: "validationPredicate.3"
            predicate: "!rule.0 && !(rule.1 || rule.2)"
            category: "VVPP33"
          - label: "validationPredicate.4"
            predicate: "!rule.0 || !(rule.1 && rule.2)"
            category: "VVPP44"
            action: DROP
          - label: "validationPredicate.5"
            predicate: "rule.0 || !(rule.3 && rule.2)"
            category: "VVPP55"
          - label: "validationPredicate.6"
            predicate: "rule.1 || !(rule.3 && rule.2)"
            category: "VVPP66"
            action: DROP
```

## Slicing Fields

Fields can be configured to be sliced. This is only supported for String type values.

**Configuration Example**

``` yaml
topology:
- stage: Validation
  config:
    successDestination: $s_SuccessStage
    errorDestination: $s_ErrorStage
    rules:
    - label:  "rule.0"
      fields: ["RecordType[3:10]", "OfferType[:]"]
      regexp: "^[a-zA-Z]+$"
      category: "VV00000"
```

!!! note
    It is mandatory to add a double quote to the fields configuration when using the slicing feature with YAML Array bracket instead of bullet point array. 

**Example of Fields Configuration with YAML Array Bracket**

``` yaml
fields: ["RecordType[3:10]", "OfferType[:]"]
```

**Example of Fields Configuration with YAML Bullet Point Array**

``` yaml
fields:
   - RecordType[3:10]
   - OfferType[:]
```

**Example of Slicing Configuration with Sample String: "123456789"**

!!! note
    The slicing field syntax must contain all the "[:]" characters.

*   [1:] = 123456789 (1st character to end)

*   [9:] = 9 (9th character to end)

*   [10:] = "", empty String (10th character to end)

*   [:1] = 1 (start character to 1st character)

*   [:2] = 12 (start character to 2nd character)

*   [:9] = 123456789 (start character to 9th character)

*   [:10] = 123456789 (start character to 9th character, 10th character does not exist)

*   [1:1] = 1 (1st character to 1st character)

*   [8:9] = 89 (8th character to 9th character)

*   [9:9] = 9 (9th character to 9th character)

*   [9:10] = 9 (9th character only, 10th character does not exist)

*   [10:11] = Empty String (10th character to 11th character, does not exist)

*   [:] = 123456789 (1st character to end)

*   [] = 123456789 (1st character to end)

*   [1,2] = 123456789 (1st character to end) because this does not consider as slicing field.

The following slicing configurations are invalid and will throw errors during the Streamer startup:

*   [-2:0] = Negative index is not supported for slicing

*   [0:]   = 0 index is not supported only numbers > 0 are accepted as index

*   [:0]   = 0 index is not supported only numbers > 0 are accepted as index

*   [:-1]  = Negative index is not supported for slicing

*   [3:2]  = End index must be greater than the start index

The following slicing configurations are invalid where validation will fail and displays a warning message:

*   Wrong bracket is used. For example, (1:2).

*   Slicing of fields that do not exist.

## Group

This configuration can group a single or multiple rules into an activation-group. In the activation-group, only the first failed rule (rule with higher salience) will be triggered.
All other pending rules from the same activation-group are not executed.

!!! note
    When one of the rules in the activation-group fails, the other rules from the same activation-group will be treated as failed as well.

**Example of Group Configuration:**

``` yaml
...
rules:
- label: rule.0
  fields: ["serial1", "serial2"]
  regexp: "(KKK)\\d{10}"
  group: "GR001"
  category: "REGEX001"
- label: rule.1
  fields: ["serial3"]
  regexp: "\\d{4}"
  group: "GR001"
  category: "REGEX002"
- label: rule.2
  fields: ["volume"]
  gt: 10000
  group: "GR002"
  category: "RANGE001"
 validationPredicates:
 - label: "validationPredicate.0"
   predicate: "rule.0 && rule.1"
   group: "GP001"
   category: "VVPP00"
 - label: "validationPredicate.1"
   predicate: "rule.0 || rule.1"
   category: "VVPP11"
 - label: "validationPredicate.2"
   predicate: "!rule.0"
   group: "GP001"
   category: "VVPP22"
```

## Configuring Forwarding to a Stage or to a Specific Topic

The `config/successDestination` configuration property was introduced to support:

*   sending the records directly to a topic after the logic for this stage has completed skipping all the downstream stages, or

*   sending the records to a specific stage downstream and skip the stages in between.

`successDestination` is the topic or the stage that the records will be forwarded after the logic for this stage is completed.

`errorDestination` is required in the validation stage, and any record that fails to validate during the hookpoint will be sent to this topic.

The syntax for forwarding to a stage is `$s_` followed by the `alias` of the stage that the records will be forwarded to.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 successDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

!!! note
    If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Validation
    config:
      errorDestination: error-topic
      rules:
        - label: rule.0
          required: [RecordType,location,city,country,balance,subscriberId]
          category: "VT100001"
      successDestination: $s_validation.2
    alias: validation.1
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      selectKeys: country
      storeName: streams-aggregate-store-2
      errorTopic: streams-error
      timeWindow: 2m
    alias: aggregation.1
  - stage: Validation
    config:
      rules:
        - label: rule.0
          required: [RecordType,location,city,country,balance,subscriberId]
          category: "VT100001"
      errorDestination: error-topic
      successDestination:  streams-validation-topic
    alias: validation.2
```

In this example,

*   the records that are successfully processed by `validation.1` stage will be sent directly to `validation.2` stage, `aggregation.1` will be skipped.

*   the records that are successfully processed by `validation.2` stage will be sent directly to the streams-validation-topic.

## Support for Functions in Streamer Validation Stage

For more information, see [Validation Built-in Functions](stage_validation_functions.md).
