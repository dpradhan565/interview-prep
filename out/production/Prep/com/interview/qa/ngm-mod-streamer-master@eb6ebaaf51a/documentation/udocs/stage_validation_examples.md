# Validation Stage Examples

This page contains some examples for the Validation stage.

## Date Range Rule Validation Examples

Date range rule validation includes `dateTimeFormat`, `dateAfter`, `dateBefore`, `dateAfterOffset`, or `dateBeforeOffset` configuration.

### Fixed Date Scenario
#### Use Case Example

The `offer_date` date must be between 1st January 2023 00:00:00 Dublin time zone (inclusive) to 31st December 2023 23:59:59 Dublin time zone (inclusive). 
`offer_date` value uses the "yyyy-MM-dd HH:mm:ss zzzz" format. If the date falls outside of the date range, the "DATE001" category is added to the record header.

**Configuration**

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
      rules:
      -  labels: rule.1
         fields : [offer_date]
         dateTimeFormat: "yyyy-MM-dd HH:mm:ss zzzz"
         dateAfter: "2022-12-31 23:59:59 Europe/Dublin"
         dateBefore: "2024-01-01 00:00:00 Europe/Dublin"
         category: "DATE001"
      action: KEEP
```

**Summary**

* `dateAfter` is configured as "2022-12-31 23:59:59 Europe/Dublin" instead of "2023-01-01 00:00:00 Europe/Dublin" because the `dateAfter` value is not inclusive when comparing the date. 
   With this configured value, a record with "2022-12-31 23:59:59 Europe/Dublin" is treated as an invalid record. While a record with "2023-01-01 00:00:00 Europe/Dublin" is treated as a valid record. 

* `dateBefore` behaves the same as `dateAfter` configuration.

### Daylight Savings Scenario
#### Use Case Example

The `offer_date` date must be after 26th March 2023 01:00:00 Dublin time zone. `offer_date` value uses the "yyyy-MM-dd HH:mm:ss zzzz" format. 
If the date falls outside of the date range, the record is dropped.

**Configuration**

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
      rules:
      -  labels: rule.1
         fields : [offer_date]
         dateTimeFormat: "yyyy-MM-dd HH:mm:ss zzzz"
         dateAfter: "2023-03-26 01:00:00 Europe/Dublin"
      action: DROP
```

**Summary**

* Streamer will automatically convert "2023-03-26 01:00:00 Europe/Dublin" to "2023-03-26 02:00:00 Europe/Dublin" due to daylight savings. In the real world, Dublin daylight savings starts on 26th March 2023 01:00:00. The 26th March 2023 01:00:00 clock was turned forward 1 hour later, that is to 26th March 2023 02:00:00. 