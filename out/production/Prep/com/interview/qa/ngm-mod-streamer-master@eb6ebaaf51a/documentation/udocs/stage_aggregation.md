# Aggregations Stage

The following aggregations' stages are supported:

*   Rolling Aggregation
*   Time Windowed Aggregation
*   Session Based Aggregation
*   Bill Cycle Aggregation

Alternatively, Streamer supports the Re-Rating Support feature for certain stages.

## Rolling Aggregation

Performs rolling aggregation on the input stream and outputs the current snapshot of the aggregation result to the output stream.
Records are grouped by the key, which may be a list of Avro field paths, or a script function that returns the key value. When the key is not provided, the key in the topic will be used.

Basic aggregate functions such as first value, last value, min value, max value, count, and sum are provided out of the box.
JavaScript and a separate aggregation schema may be required for complex aggregation.

By default, the aggregation result is written to the output topic as is. You may provide a separate output schema to restructure the records.

**Example**

``` yaml
topology:
  - stage: Aggregation
    config:
      script: /home/openet/sample.js
      selectKeys: f1
      countFields: f2
      firstValueFields: f3, f2:f2\_first
      lastValueFields: f4
      maxFields: f5
      minFields: f6
      sumFields: f7
      concatFields: f8
      aggregateSchema: /home/openet/aggregate.avsc
      outputSchema: /home/openet/output.avsc
```

## Time Windowed Aggregation

Performs windowed aggregation on the input stream and outputs the 'final' aggregation result, per window, per grouped key to the output stream.
Windows are based on the message timestamp. When configured with the `eventTime` property, the message timestamp may be replaced with a Record timestamp using the Avro field path.

All windows are closed at a specified interval, and final results are emitted.

Windowed aggregation supports purging the aggregating record in the state store for re-rating purposes. It resets the record in the state store when the flag "purge" in headers equals "1" or when `purgePredicate` equals "true".

If any cycle is missed, records that are to be emitted in that cycle will be flushed during startup.
For example, if the Streamer crashes before the flush time and restarts only after the flush time, all the records presented in the state store that should have been flushed will be flushed during the start time.

!!! note
    After the steamer restarts, the state store records that missed their flush time will be flushed immediately only if flushInactivity/pastWindowFlushInactivity is not configured.

The two types of supported Time Windowed aggregation are as follows:

*   Time Window
*   Cron Schedules

### Time Window

This aggregation is based on `timeWindow` configuration where duration is specified. Window boundaries are fixed based on this.

**Example**

The following configuration illustrates a sample aggregation window when `timeWindow` is configured as 24h or 1d.

``` yaml
stages: Aggregation
aggregation:
    script: /home/openet/sample.js
    selectKeys: f1
    countFields: f2
    firstValueFields: f3
    lastValueFields: f4
    maxFields: f5
    minFields: f6
    sumFields: f7
    aggregateSchema: /home/openet/aggregate.avsc
    outputSchema: /home/openet/output.avsc
    timeWindow: 24h
    flushInactivity: 1m
    reportAt: 06:00:00
    flushPredicate: type == 1
    gracePeriod: 1m
    storeName: aggr-store
    purgeGracePeriod: 1m
    purgePredicate: status=="guided"
    purgeValueChange: status:Rated
eventTime: f9
eventTimeFormat: yyyyMMddHHmmss
```

| Window | Start               | End                 |
|--------|---------------------|---------------------|
| 1      | 2022-07-01 00:00:00 | 2022-07-01 23:59:59 |
| 2      | 2022-07-02 00:00:00 | 2022-07-02 23:59:59 |
| 3      | 2022-07-03 00:00:00 | 2022-07-03 23:59:59 |
| 4      | 2022-07-04 00:00:00 | 2022-07-04 23:59:59 |

### Cron Schedules

This aggregation is based on the `cronSchedules` configuration, on which the emit schedule and aggregation window boundaries are based upon.
The default window boundaries are in UTC time. Optionally, `cronTimezone` can be configured to overwrite this.

```
    ┌───────────── second (0-59)
    │ ┌───────────── minute (0 - 59)
    │ │ ┌───────────── hour (0 - 23)
    │ │ │ ┌───────────── day of the month (1 - 31)
    │ │ │ │ ┌───────────── month (1 - 12) (or JAN-DEC)
    │ │ │ │ │ ┌───────────── day of the week (0 - 7)
    │ │ │ │ │ │          (0 or 7 is Sunday, or MON-SUN)
    │ │ │ │ │ │
    * * * * * *
```

For more details on CronExpression, see [Class CronExpression](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/scheduling/support/CronExpression.html).

**Example 1**

The following configuration illustrates a sample for the aggregation window on a daily basis in the midnight America/New_York time zone.

``` yaml
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    cronSchedules:
      - 0 0 0 * * *
    cronTimezone: America/New_York
    aggregateSchema: /home/openet/aggregate.avsc
    storeName: streams-aggregate-store
```

| Window | Start               | End                 |
|--------|---------------------|---------------------|
| 1      | 2022-08-09 04:00:00 | 2022-08-10 03:59:59 |
| 2      | 2022-08-10 04:00:00 | 2022-08-11 03:59:59 |
| 3      | 2022-08-11 04:00:00 | 2022-08-12 03:59:59 |

**Example 2**

The following configuration illustrates a sample for the aggregation window every second and fourth Monday of the month.

``` yaml
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    cronSchedules:
      - 0 0 0 ? * MON#2
      - 0 0 0 ? * MON#4
    aggregateSchema: /home/openet/aggregate.avsc
    storeName: streams-aggregate-store
```

| Window  | Start               | End                 |
|---------|---------------------|---------------------|
| 1       | 2022-06-27 00:00:00 | 2022-07-10 23:59:59 |
| 2       | 2022-07-11 00:00:00 | 2022-07-24 23:59:59 |
| 3       | 2022-07-25 00:00:00 | 2022-08-07 23:59:59 |
| 4       | 2022-08-08 00:00:00 | 2022-08-21 23:59:59 |

### Flushing Missed Cycle Records on Startup

A record misses a cycle if the current system time is after the expected flush time for that window where it is after a time window ends for that record. This also happens after the report time (if `reportAt` is configured), and it is after the grace period time (if `gracePeriod` is configured), or it is after flush inactivity time (if `flushInactivity` or `pastWindowFlushInactivity` is configured).

**Example 1**

The following configuration illustrates a sample for time window aggregation with windows configured as 24h or 1d.

``` yaml
eventTime: eventTime
stages: Aggregation
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    aggregateSchema: /home/openet/aggregate.avsc
    timeWindow: 24h
    storeName: agg-state-store
```

| Window | Start               | End                 | Flush Time          |
|--------|---------------------|---------------------|:--------------------|
| 1      | 2022-08-01 00:00:00 | 2022-08-01 23:59:59 | 2022-09-01 00:00:00 |
| 2      | 2022-09-01 00:00:00 | 2022-09-01 23:59:59 | 2022-10-01 00:00:00 |

* If the Streamer crashes and during startup, the current system time is `2022-09-01 03:00:00`, and
    * There is a record in the state store with event time: `2022-08-01 23:00:00`—it will be considered a missed cycle or past window record and flushed immediately at startup.
    * There is a record in the state store with event time:`2022-09-01 01:00:00`—it will be considered a current window record and not flushed.

**Example 2**

The following configuration illustrates a sample for time window aggregation with windows configured as 24h or 1d and with report time daily at 3 am.

``` yaml
eventTime: eventTime
stages: Aggregation
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    aggregateSchema: /home/openet/aggregate.avsc
    timeWindow: 24h
    reportAt: "03:00"
    storeName: agg-state-store
```

| Window | Start               | End                 | Flush Time          |
|--------|---------------------|---------------------|:--------------------|
| 1      | 2022-08-01 00:00:00 | 2022-08-01 23:59:59 | 2022-09-01 03:00:00 |
| 2      | 2022-09-01 00:00:00 | 2022-09-01 23:59:59 | 2022-10-01 03:00:00 |

Considering the case where:

*   the Streamer crashes at `2022-08-01 23:00:00`—before the end of window 1.
*   it has a record in the state store with event time: `2022-08-01 18:00:00`—record belongs to window 1.
*   if the Streamer restarts at: `2022-09-01 01:00:00`—the record will not be flushed because it has not passed the `reportAt` time for that window.
*   if the Streamer restarts at: `2022-09-01 03:30:00`—the record will be flushed at startup because the `reportAt` time for the window has passed.

**Example 3**

The following configuration illustrates a sample for time window aggregation with windows configured as 24h or 1d with a grace period of 3h.

``` yaml
eventTime: eventTime
stages: Aggregation
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    aggregateSchema: /home/openet/aggregate.avsc
    timeWindow: 24h
    gracePeriod: 3h
    storeName: agg-state-store
```

| Window | Start               | End                 | Flush Time          |
|--------|---------------------|---------------------|:--------------------|
| 1      | 2022-08-01 00:00:00 | 2022-08-01 23:59:59 | 2022-09-01 02:59:59 |
| 2      | 2022-09-01 00:00:00 | 2022-09-01 23:59:59 | 2022-10-01 02:59:59 |

In an example where:

*   the Streamer crashes at `2022-08-01 23:00:00`—before the end of window 1.
*   it has a record in the state store with event time: `2022-08-01 18:00:00`—record belongs to window 1.
*   if the Streamer restarts at `2022-09-01 01:00:00`—the record will not be flushed because the `gracePeriod` time for that window has not passed.
*   if the Streamer restarts at `2022-09-01 03:30:00`—the record will be flushed at startup because the `gracePeriod` time for the window has passed.

**Example 4**

The following configuration illustrates a sample for Cron schedules time window aggregation window on a daily basis at midnight America/New_York time zone and a `gracePeriod` of 90m.

``` yaml
eventTime: eventTime
stages: Aggregation
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    aggregateSchema: /home/openet/aggregate.avsc
    cronSchedules:
      - 0 0 0 * * *
    cronTimezone: America/New_York
    gracePeriod: 90m
    storeName: agg-state-store
```

| Window | Start               | End                 | Flush Time          |
|--------|---------------------|---------------------|:--------------------|
| 1      | 2022-09-01 05:00:00 | 2022-10-01 04:59:59 | 2022-10-01 06:29:59 |
| 2      | 2022-10-01 05:00:00 | 2022-11-01 04:59:59 | 2022-11-01 06:29:59 |

In an example where:

*   the Streamer crashes at `2022-10-01 05:30:00`—after the end of window 1 but before the end of the grace period time.
*   it has a record in the state store with event time: `2022-09-01 10:00:00`—the record belongs to window 1.
*   if the Streamer restarts at: `2022-09-01 06:00:00`—the record will not be flushed because the `gracePeriod` time for that window has not passed.
*   if the Streamer restarts at: `2022-09-01 08:00:00`—the record will be flushed at startup because the `gracePeriod` time for the window has passed.

**Example 5**

The following configuration illustrates a sample for time window aggregation window hourly with a flush inactivity of 6m.

``` yaml
eventTime: eventTime
stages: Aggregation
aggregation:
    selectKeys: columnA
    countFields: columnC
    sumFields: columnD
    minFields: columnE
    maxFields: columnF
    firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
    lastValueFields: columnG, columnH, columnJ
    aggregateSchema: /home/openet/aggregate.avsc
    timeWindow: 1h
    flushInactivity: 6m
    storeName: agg-state-store
```

| Window | Start               | End                 |
|--------|---------------------|---------------------|
| 1      | 2022-09-01 13:00:00 | 2022-09-01 13:59:59 |
| 2      | 2022-09-01 14:00:00 | 2022-09-01 14:59:59 |

In an example where:

*   the Streamer receives a record with event time: `2022-09-01 13:20:00`—it belongs to window 1 and if no more records are received from the report time for that window will be at `2022-09-01 13:26:00`.
*   the Streamer crashes at `2022-10-01 13:22:00`—before the end of the window and before the flush inactivity time passed.
*   if the Streamer restarts at: `2022-09-01 13:24:00`—the record will not be flushed because the `flushInactivity` time for that window has not passed.
*   if the Streamer restarts at: `2022-09-01 13:27:00`—the record will be flushed at startup because the `flushInactivity` time for the window has passed.

## Session Based Aggregation

Stream is "sessionized" into windows. Each window is dynamically sized and non-overlapping.
The opening of the window is determined by testing a Start predicate provided by the user. The window is closed when the session is complete or timed out.

A session is complete when the Stop predicate is satisfied where the number of records matches the sequence offset. Sequence offset is defined as the sequence number found in the Stop record minus the sequence number found in the Start record. A sequence check is only performed if you provide an Avro field path for the sequence number.
Predicate is a Nashorn-based JavaScript. All field values are populated into the script context before evaluating the predicate. The use of equality, relational, and logical operators is permitted. For example, "field1 == value1 && field2 > value2".

A session is timed out when the current stream time minus the session opening time (or the earliest time if the Start record is not recorded) exceeds the session maximum window value (`sessionMaxWindow`). By default, the stream time derives from the message timestamp. The stream time may derive from the record timestamp through `eventTime` and `eventTimeFormat` properties.

The session processing times out when the session is not closed after the session timeout value (`sessionTimeout`). The session processing timeout does not use message timestamps but uses the processing timestamps. The session processing timeout is a safeguard mechanism to avoid unclosed sessions. If the closing message is not processed, the session is closed after the session processing timeout.

When the window is closed, the aggregated values are forwarded to the downstream processors. The values are reset and not rolled into the next window.
Aggregated values are suppressed for a partial session or window that has not been closed.

**Example**

``` yaml
topology:
  - stage: Aggregation
    config:
      script: /home/openet/sample.js
      selectKeys: f1
      countFields: f2
      firstValueFields: f3
      lastValueFields: f4
      maxFields: f5
      minFields: f6
      sumFields: f7
      concatFields: f8
      aggregateSchema: /home/openet/aggregate.avsc
      outputSchema: /home/openet/output.avsc
      sessionTimeout: 3h
      sessionMaxWindow: 1h
      startPredicate: type == 1
      stopPredicate: type == 3
      sequenceNumber: f8
      gracePeriod: 10m
      storeName: aggr-store
eventTime: f9
eventTimeFormat: yyyyMMddHHmmss
```

## Bill Cycle Aggregation

The Bill Cycle Aggregation performs aggregation based on a monthly subscription cycle.
Similar to the Time Window aggregation, Bill Cycle Aggregation is based on the message timestamp but can be replaced with the `eventTime` property. 

The monthly cycle start and end day are either defined by the `cycleStartDay` or `cycleEndDay` fields. For example:

*   The subscriber has a bill cycle start day of the 18th:

    *   A cycle usage is aggregated from the 18th of the month (start of the day) until the 17th of the next month (end of the day). On the 18th of the next month, a new aggregation is opened.

*   The subscriber has a bill cycle end day of the 18th:

    *   A cycle usage is aggregated from the 19th of the month (start of the day) until the 18th of the next month (end of the day). On the 19th of the next month, a new aggregation is opened.

If the cycle end day does not exist. For example, the cycle day is defined as "31" and the current month is February; the subscription cycle end day will take the previous existing day̶28 Feb (for a non-leap year).
If the cycle start day does not exist. For example, the cycle day is defined as "31" and the current month is February, the subscription cycle start day will take the next existing day—01 Mar.

The Bill Cycle Aggregation, by default, uses UTC to create a cycle, but you can overwrite it with `cycleTimeZone`.

Bill Cycle Aggregation supports purging the aggregating record in the state store for re-rating purposes. It resets the record in the state store when the flag "purge" in headers equals "1" or when `purgePredicate` equals 'true'.

**Example**

``` yaml
topology:
  - stage: Aggregation
    config:
      script: /home/openet/sample.js
      cycleEndDay: v2 // or cycleStartDay: v2
      cycleTimeZone: v3
      selectKeys: f1
      countFields: f2
      firstValueFields: f3
      lastValueFields: f4
      maxFields: f5
      minFields: f6
      sumFields: f7
      concatFields: f8
      aggregateSchema: /home/openet/aggregate.avsc
      outputSchema: /home/openet/output.avsc
      gracePeriod: 1m
      storeName: aggr-store
      purgeGracePeriod: 1m
      purgePredicate: status=="guided"
      purgeValueChange: status:Rated
      pastCycleGracePeriod: 30m
eventTime: f9
eventTimeFormat: yyyyMMddHHmmss
```

### Aggregation for Late Arrival Events (lateEventHandling) and Grace Period (pastCycleGracePeriod)

The configuration of `lateEventHandling` in the Aggregation stage allows you to handle late arrival events. The allowed values for this configuration are `pastCycle` and `currentCycle`, which will be elucidated in the following subsections, having `pastCycle` as the default behavior.

The Bill Cycle Aggregation supports a late arrival event within the grace period where the configuration is `pastCycleGracePeriod`, and it will receive a value that represents an amount of time, such as `1m = 1 minute`.

Based on the following proposed diagram, the start of a new cycle is on May 25, and four events occur from the new cycle—Event#1, dated May 23. Event#2 was dated May 24 and was received on May 25. Event#3 arrives on May 26 and is dated on May 24. And at last, Event#4, dated May 27.

The following configuration illustrates the available option and behavior for different scenarios.

![Aggregation Diagram](./images/andf-lateEventHandling-gracePeriod.png)

#### Late Event Handling - pastCycle

*   If the event is received with `gracePeriod` configured:

```yaml
topology:
  - stage: Aggregation
    config:
      script: /home/openet/hookpoints/hookpoint.js
      selectKeys: subscriber_id
      sumFields: used
      firstValueFields: subscriber_id
      lastValueFields: eventTime
      cycleEndDay: cycle_day
      aggregateSchema: /home/openet/schemas/aggregate.avsc
      storeName: streams-aggregate-store-9
      lateEventHandling: pastCycle
      pastCycleGracePeriod: 50m
```

Events #1, #2, and #3 from the proposed diagram and configuration encompass the previous billing cycle. Event#2 is received within the grace period. Event#3 is flushed the moment it arrives since the `lateEventHandling` is `pastCycle`. The current cycle will only have Event#4.

*   If no grace period is received:

```yaml
topology:
- stage: Aggregation
  config:
    script: /home/openet/hookpoints/hookpoint.js
    selectKeys: subscriber_id
    sumFields: used
    firstValueFields: subscriber_id
    lastValueFields: eventTime
    cycleEndDay: cycle_day
    aggregateSchema: /home/openet/schemas/aggregate.avsc
    storeName: streams-aggregate-store-9
    lateEventHandling: pastCycle
```

Based on the proposed diagram and configuration, Events #1, #2, and #3 comprehend the previous billing cycle. Since no grace period is configured for this scenario, Event#2 and Event#3 will be flushed when they arrive. The current cycle will have only Event#4.

#### Late Event Handling - currentCycle

*   If the event is received after the configured `gracePeriod`:

```yaml
topology:
- stage: Aggregation
  config:
    script: /home/openet/hookpoints/hookpoint.js
    selectKeys: subscriber_id
    sumFields: used
    firstValueFields: subscriber_id
    lastValueFields: eventTime
    cycleEndDay: cycle_day
    aggregateSchema: /home/openet/schemas/aggregate.avsc
    storeName: streams-aggregate-store-9
    lateEventHandling: currentCycle
    pastCycleGracePeriod: 50m
```

Based on the proposed diagram and configuration, Event#1 and Event#2 comprehend the previous billing cycle. Events #3 and #4 will be aggregated to the current billing cycle.

*   If no grace period is configured:

```yaml
topology:
- stage: Aggregation
  config:
    script: /home/openet/hookpoints/hookpoint.js
    selectKeys: subscriber_id
    sumFields: used
    firstValueFields: subscriber_id
    lastValueFields: eventTime
    cycleEndDay: cycle_day
    aggregateSchema: /home/openet/schemas/aggregate.avsc
    storeName: streams-aggregate-store-9
    lateEventHandling: currentCycle
```

Based on the proposed diagram and configuration, Event #1 comprehends the previous billing cycle. Events #2, #3, and #4 will be aggregated to the current billing cycle.

## Re-Rating Support

You will need to re-rate or re-calculate the events when aggregation is running. To achieve this, send some flags to inform the Streamer to reset the aggregating results in the state store. Then, send the updated events.

!!! note
    Currently, only Bill Cycle and Time Windowed Aggregation support re-rating.

By default, you can set the header "purge=1" to re-rate the first record. Alternatively, use the `purgePredicate` configuration and set the re-rate flag in the record field.

ANDF Streamer also introduces the `purgeGracePeriod` and `purgeValueChange` to fulfill certain operations. For more details on these configurations, see [Time Windowed Aggregation](#time-windowed-aggregation) and [Bill Cycle Aggregation](#bill-cycle-aggregation) sections.

## Partial Key Purge Support

`purgeKeyIndex` configuration is introduced in Time Window Aggregation and Bill Cycle Aggregation, an enhanced re-rating feature to support partial key purge aggregating records from the state store.

When `purgeKeyIndex` 3 is configured, the Streamer Aggregation stage receives a purge flag record, and it will purge all records that matches the first three field value of `selectKey` from the state store instead of purging the record that matches the entire value of `selectKey`.

Once `purgeKeyIndex` is configured, the purge flag record will not aggregate as a new aggregating record per the original re-rating feature.

Also, when `purgeKeyIndex` is configured, `purgeValueChange` and `purgeGracePeriod` will not affect any aggregating record.

**Note:** Using or changing `purgeKeyIndex` on a running cluster with already processed data can introduce aggregation of the same key records result being aggregated separately instead of aggregating them together. This is because changing `purgeKeyIndex` will change the data partitioning logic in Streamer aggregation.

For example,

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Aggregation
    config:
      timeWindow: 5h
      selectKeys: country,type,ban,subscribeid
      lastValueFields: country,type,ban,subscribeid,status
      sumFields: octet
      aggregateSchema: /home/openet/aggregate.avsc
      storeName: aggr-store
      purgePredicate: status=="purge"
      purgeKeyIndex: 3
```

**Test Input Data**

```
{"country": "Malaysia", "type": "data", "ban": 2, "subscribeid": "1001", "status": "continue", "octet": 20}
{"country": "Malaysia", "type": "data", "ban": 2, "subscribeid": "1002", "status": "continue", "octet": 20}
{"country": "Malaysia", "type": "sms", "ban": 2, "subscribeid": "1003", "status": "continue", "octet": 20}
{"country": "Malaysia", "type": "data", "ban": 2, "subscribeid": "1001", "status": "purge", "octet": 20}
{"country": "Malaysia", "type": "data", "ban": 2, "subscribeid": "1002", "status": "continue", "octet": 20}
```

With Streamer configuration and test input data above, the arrival of the fourth record (purge flag record) will delete the state store aggregating records that match country="Malaysia", type="data" and ban=2.

**Expected Output Data**

```
{"country": "Malaysia", "type": "sms", "ban": 2, "subscribeid": "1003", "status": "continue", "octet": 20} ## partial key not match, hence record not deleted
{"country": "Malaysia", "type": "data", "ban": 2, "subscribeid": "1002", "status": "continue", "octet": 20} ## 5th record after purge flag record
```

## Configuring Forwarding to a Stage or a Specific Topic

The `config/successDestination` and `config/errorDestination` configuration properties were introduced for all aggregation types to support:
* sending the records directly to a topic after the logic for this stage has been completed, skipping all the downstream stages, or
* sending the records to a specific stage downstream and skipping the stages in between.

`successDestination` is the topic or the stage that the records will be forwarded after the logic for this stage is completed.
`errorDestination` is the topic or the stage to forward the error records.

The syntax for forwarding to a stage is `$s_` followed by the `alias` of the stage to which the records will be forwarded.

```
 successDestination: output-topic - the records will be forwarded directly to this topic and skip all downstream stages.
 errorDestination: $s_enrich - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any stage in between them.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

**Sample Streamer Configuration**

```yaml
topology:
  - stage: Aggregation
    config:
      script: /home/openet/aggregation.js
      aggregateSchema: /home/openet/aggregate.avsc
      storeName: streams-aggregate-store-2
      selectKeys: country
      timeWindow: 2m
      successDestination: streams-aggregate-topic
      errorDestination: $s_route.2
      errorTopic: streams-error
    alias: aggregation.1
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
        - predicate: country=="canada"
          destination: streams-route-2
      defaultDestination: streams-route-default-2
      errorTopic: streams-route-error-2
      mode: ROUTE
    alias: route.2
```

In this example,

*   the records that are successfully processed by `aggregation.1` stage will be sent only to `streams-aggregate-topic` and will skip all the downstream stages.
*   the error records will be sent directly to `route.2` stage, `route.1` will be skipped.
*   `errorDestination` takes precedence over `errorTopic`. In the case where both are configured, `errorTopic` is ignored.

## UUID Header in Aggregation Stage

This section describes the implementation of a UUID header in the Aggregation stage to aggregate processing of records.
A UUID will be added to both the aggregate records and corresponding input records where the stamped input records are forwarded to the topic specified in `correlatedDetailTopic`.

If `partialTopic` is configured, the UUID header will also be added to the partial aggregate records.

!!! note
    Partial topic only applies to the Time Window and BillCycle Aggregation. It is not applicable for Session Aggregation.

The common configurations such as 'config/correlatedDetailTopic' topic name, support this feature across the aggregation types.

The UUID header with the name "aliasnameAGGREGATE_UUID" (default: "AGGREGATE_UUID") can handle multiple aggregation stages if an alias is configured.
If an alias-specific UUID exists, it will be overwritten with a new UUID.

!!! note
    Currently, the UUID functionality is not applicable for rolling aggregation.

**Example**

``` yaml
topology:
  - stage: Aggregation
    config:
      scriptMapKeyType: UTF8
      selectKeys: f1
      lastValueFields: f1,f2
      concatFields: f3
      sumFields: v1
      timeWindow: 2m
      correlatedDetailTopic: testCorrelatedTopic
      aggregateSchema: /home/openet/aggregate.avsc
      storeName: window-aggregation-store
```

## Aggregation Schema Update during Aggregation Cycle

!!! note
    An aggregation schema update means a new field is added or an old field is removed.

When there is an aggregation schema update during an aggregation cycle, the aggregation schema update will work as follows:

1.  If some records are in the state store after an aggregation schema update and it is after a time window expires, the records will be enriched with the default updated aggregate schema values and flushed to the output topic.
    In case of any errors that occur during the schema aggregation, the default enrichment values (unknown scenario) of the state store records will flush to the output topic but without the enriched fields (matching the old aggregate schema).

2.  If new records produced with the same keys are presented in the state store, the state store records will be enriched with the default updated aggregate schema values first and then aggregated with new records.
    In case of any errors that occur during the schema aggregation, the default enrichment values (unknown scenario) of the state stored records will flush to the output topic but without the enriched fields.
    New input records will flush to the error topic.

3.  Any new incoming records where the keys are not presented in the state store will aggregate as usual.

## Automatic Cleanup of Repartition Topics

This feature introduces the ability to automatically clean up repartition topics used by the Streamer.
By enabling the `repartitionTopicAutoCleanup` property, resource management is enhanced, and unnecessary retention of intermediate data is prevented.

**Key Property**

`repartitionTopicAutoCleanup: true`

When this property is set to 'true', the repartition topic used will follow the name pattern:

```php
<appId>-<storeName>-repartition
```

**Configuration Example**

```yaml
streamerConfig:
  bootstrapServers: odf-cluster-kafka-bootstrap:9092
  schemaRegistryUrl: http://odf-cluster-schema-registry:8081
  appId: ngmstreamerbillcycle
  inputTopics:
    - streams-input
  outputTopic: streams-output
  numStreamThreads: 1
  eventTime: eventTime
  topology:
    - stage: Aggregation
      config:
        repartitionTopicAutoCleanup: True
        selectKeys: columnA,columnB,columnG
        countFields: columnC
        sumFields: columnD
        minFields: columnE
        maxFields: columnF
        firstValueFields: columnB, columnI, columnJ.columnJ_1:columnJ_1_first
        lastValueFields: columnG, columnH, columnJ, columnA2
        cycleEndDay: columnL
        purgePredicate: columnG == true
        purgeKeyIndex: 2
        flushInactivity: 1m
        aggregateSchema: /home/openet/schemas/aggregate.avsc
        storeName: streams-aggregate-store-3
```

In this example, the repartition topic, `ngmstreamerbillcycle-streams-aggregate-store-3-repartition` is in use.

## Maximum Flush Duration

Bill Cycle and Time Windows allow the controlling of the maximum flush duration time by setting `flushDurationMs`. The flush should happen in small intervals to allow flushing all records without triggering a re-balance or a transaction timeout.
The default flush duration time is 60 seconds (_60000_), but as the state store grows, the flush operation can impact polling performance. Reducing the `flushDurationMs` will allow flushing less records per minute but without impacting input throughput.

```yaml
streamerConfig:
  bootstrapServers: odf-cluster-kafka-bootstrap:9092
  schemaRegistryUrl: http://odf-cluster-schema-registry:8081
  appId: ngmstreamerbillcycle
  inputTopics:
    - streams-input
  outputTopic: streams-output
  numStreamThreads: 1
  eventTime: eventTime
  topology:
    - stage: Aggregation
      config:
        aggregateSchema: /home/openet/schemas/aggregate.avsc
        outputSchema: /home/openet/schemas/output.avsc
        script: /home/openet/hookpoints/aggregate.js
        timeWindow: 24h
        flushInactivity: 1h       ## flushInactivity forces flush to check the records every minute
        storeName: streams-aggregate-store
        flushDurationMs: 45000    ## limit the flush in 45s, reserving at least 15s to poll
```

The value of `flushDurationMs` should not be greater than 60 seconds (_60000_) because it can impact processing. Depending on your use case, `flushDurationMs` can be configured to prioritize either processing throughput (lower values) or flushing frequency (higher values).
