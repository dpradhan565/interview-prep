# Mapping Time Manipulation Functions

The time manipulation functions provide you with the ability to execute built-in functions or your own custom JavaScript functions to produce a specific value that you want to map into the target fields.

## Built-in Function

A built-in function is provided in the product and referenced with `$f_functionName` or `f.functionName` ("`f.`" will be deprecated).

The built-in function is called from a custom JS file as described in the [Using Built-in Function in Mapping](#using-built-in-function-in-mapping) section.

The arguments passed to a built-in function consist of constants (enclosed in single quotes), the result of a derived field mapping, or an individual field within a record structure where in the last case, the field will hold a single value, an array and map. 
These functions are described in the following built-in function list.

### Available Built-in Functions

| Function        | Parameters                                      | Description                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | Example                                                                                                                                                                                                                                                                                                                                                                                                                                                         | Return Type         
|-----------------|-------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------
| `date`          | String seconds, String timezoneHandle           | String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. String timezoneHandle is a time zone. If this argument is not specified, it is assumed to be the default time zone for that context. Both are optional. This method return date in the YYYYMMDD format.                                                                                                                                                                              | $f_getDate('1696526846') the output is 20231005.                                                                                                                                                                                                                                                                                                                                                                                                                | String              
| `localtime`     | String seconds, String timezoneHandle           | String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. String timezoneHandle is a time zone. If this argument is not specified, it is assumed to be the default time zone for that context. Both are optional. This method return date in the HHMMSS format.                                                                                                                                                                                | $f_getLocalTime('1696526846','GMT+10:00') the output is 032726.                                                                                                                                                                                                                                                                                                                                                                                                 | String              
| `localmktime`   | String date, String time, String timezoneHandle | String date is in the YYYYMMDD format. String time is in the HHMMSS format. If this argument is not specified, a default value of "000000" is used. String timezoneHandle is a time zone. If this argument is not specified, it is assumed to be the default time zone for that context. This method returns the seconds since Epoch based on date, time, and timezone.                                                                                                                                    | getLocalMkTimeWithTimeZone('20031212','010000','Europe/Oslo') the output is 1071187200.                                                                                                                                                                                                                                                                                                                                                                         | Long                
| `gmdate`        | No args                                         | Use the `gmdate` function to get the current date in the Coordinated Universal Time (UTC). Date is in the format YYYYMMDD.                                                                                                                                                                                                                                                                                                                                                                                 | getGMDate() the output is current GMT/UTC date.                                                                                                                                                                                                                                                                                                                                                                                                                 | String              
| `gmtime`        | No args                                         | The `gmtime` function returns the current GMT time in the HHMMSS format where HH is the hour, MM is the minute, and SS is the second. The GMT time is also referred to as the Coordinated Universal Time (UTC).                                                                                                                                                                                                                                                                                            | getGMTime() the output is current GMT/UTC time.                                                                                                                                                                                                                                                                                                                                                                                                                 | String              
| `unixtime`      | No args                                         | This method is used to return the current time as a unixtime. This is the number of seconds which have elapsed since the Epoch, which is defined as 00:00:00 GM Time, January 1st, 1970.                                                                                                                                                                                                                                                                                                                   | getUnixTime() returns 1698327425.                                                                                                                                                                                                                                                                                                                                                                                                                               | Long                
| `gettimeofday`  | No args                                         | This method returns the number of seconds and microseconds since the Epoch. The value is returned in a list, where the number of seconds is the first element in the list, and the number of microseconds is the second element.                                                                                                                                                                                                                                                                           | getTimeOfDay() returns [1698328610, 570775].                                                                                                                                                                                                                                                                                                                                                                                                                    | List\<Long>         
| `strftime`      | String seconds                                  | String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. This method returns the mapping of Day name, in three-letter format—Mon, Tue, Wed, etc. The month name, in three-letter format—Jan, Feb, Mar, etc. The year in four-digit format, YYYY. For example, 2003. Month is in the MM format. Day is in the DD format. Hour is in the HH format. Minute is in the MM format. Second in the format SS.                                       | $f_strfTime('1634123456'). The output is Map of {hour=11, month=10, dayName=Wed, year=2021, monthName=Oct, day=13, second=56, minute=10}.                                                                                                                                                                                                                                                                                                                       | Map\<String,String>  
| `strftime`      | List\<String> seconds                           | Accepts the list of String and each String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. This method returns the mapping of Day name, in three-letter format—Mon, Tue, Wed, etc. The month name, in three-letter format—Jan, Feb, Mar, etc. The year in four-digit format, YYYY. For example, 2003. Month is in the MM format. Day is in the DD format. Hour is in the HH format. Minute is in the MM format. Second in the format SS.   | $f_strfTime(array_val) where the `array_val`=\["1634123456","1634127890","1634131234"].                                                                                                                                                                                                                                                                                                                                                                         | List\<Map\<String,String>>
|                 |                                                 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | The output is the List of Map of [{'hour': '11', 'month': '10', 'dayName': 'Wed', 'year': '2021', 'monthName': 'Oct', 'day': '13', 'second': '56', 'minute': '10'}, {'hour': '12', 'month': '10', 'dayName': 'Wed', 'year': '2021', 'monthName': 'Oct', 'day': '13', 'second': '50', 'minute': '24'}, {'hour': '13', 'month': '10', 'dayName': 'Wed', 'year': '2021', 'monthName': 'Oct', 'day': '13', 'second': '34', 'minute': '20'}].                        |                        
| `strftime`      | Map\<String,String> seconds                     | Accepts the map of String and each String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. This method returns the mapping of Day name, in three-letter format—Mon, Tue, Wed, etc. The month name, in three-letter format—Jan, Feb, Mar, etc. The year in four-digit format, YYYY. For example, 2003. Month is in the MM format. Day is in the DD format. Hour is in the HH format. Minute is in the MM format. Second in the format SS.    | $f_strfTime(map_val) where the `map_val`={"item1": "1634123456","item2": "1634127890","item3": "1634131234"}.                                                                                                                                                                                                                                                                                                                                                   | Map\<String, Map\<String, String>> 
|                 |                                                 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | The output is the map of Map {'item2': {'hour': '12', 'month': '10', 'dayName': 'Wed', 'year': '2021', 'monthName': 'Oct', 'day': '13', 'second': '50', 'minute': '24'}, 'item1': {'hour': '11', 'month': '10', 'dayName': 'Wed', 'year': '2021', 'monthName': 'Oct', 'day': '13', 'second': '56', 'minute': '10'}, 'item3': {'hour': '13', 'month': '10', 'dayName': 'Wed', 'year': '2021', 'monthName': 'Oct', 'day': '13', 'second': '34', 'minute': '20'}}. | 
| `timezone`      | String newTZ                                    | String newTZ is the new default time zone. This method changes the default time zone. This method returns Boolean after the timezone is modified.                                                                                                                                                                                                                                                                                                                                                          | $f_setTimeZone('GMT') of the output is set to 'true'.                                                                                                                                                                                                                                                                                                                                                                                                           | Boolean             
| `timezone`      | List\<String> newTZ                             | Accepts the list of String and each String newTZ is the new default time zone. This method changes the default time zone. This method returns a list of Boolean after the timezone is modified.                                                                                                                                                                                                                                                                                                            | $f_setTimeZone(array_val) where the `array_val`=["GMT","EST","IST"] and the output is [true, true, true].                                                                                                                                                                                                                                                                                                                                                      | List\<Boolean>             
| `timezone`      | Map\<String, String> newTZ                      | Accepts the map of String and each String newTZ is the new default time zone. This method changes the default time zone. This method returns a map of Boolean after the timezone is modified.                                                                                                                                                                                                                                                                                                              | $f_setTimeZone(map_val) where the `map_val`={"item1": "GMT","item2": "EST","item3": "IST"} and the output is {'item2': true, 'item1': true, 'item3': true}.                                                                                                                                                                                                                                                                                                     | Map\<String, Boolean>             
| `date2julday`   | String date                                     | String date is in YYMMDD format. This method returns the number of days since 1st of January.                                                                                                                                                                                                                                                                                                                                                                                                              | $f_date2julday('20230301') and the output is 60 days.                                                                                                                                                                                                                                                                                                                                                                                                           | Int                 
| `date2julday`   | List\<String> date                              | Accepts the list of String and each String date is in YYMMDD format. This method returns the number of days since 1st of January.                                                                                                                                                                                                                                                                                                                                                                          | $f_date2julday(array_val) where the `array_val`=["20230301","20230501","20230701"] and the output is [60, 121, 182].                                                                                                                                                                                                                                                                                                                                            | List\<Integer>                 
| `date2julday`   | Map\<String, String> date                       | Accepts the map of String and each String date is in YYMMDD format. This method returns the number of days since 1st of January.                                                                                                                                                                                                                                                                                                                                                                           | $f_date2julday(map_val) where the `map_val`={"item1": "20230301","item2": "20230501","item3": "20230701"} and the output is {'item2': 121, 'item1': 60, 'item3': 182}.                                                                                                                                                                                                                                                                                          | Map\<String, Integer>                 
| `julday2date`   | String days                                     | String days is the number of days since 1st of January. This method returns a date nearest to today’s date, which matches the Julian day.                                                                                                                                                                                                                                                                                                                                                                  | $f_julday2date('60') and the output is 20230301.                                                                                                                                                                                                                                                                                                                                                                                                                | String              
| `julday2date`   | List\<String> days                              | Accepts the List of String and each String days is the number of days since 1st of January. This method returns a date nearest to today’s date, which matches the Julian day.                                                                                                                                                                                                                                                                                                                              | $f_julday2date(array_val) where the `array_val`=["60","120","180"] and the output is ['20230301', '20230430', '20230629'].                                                                                                                                                                                                                                                                                                                                      | List\<String>              
| `julday2date`   | Map\<String, String> days                       | Accepts Map of String and each String days is the number of days since 1st of January. This method returns a date nearest to today’s date, which matches the Julian day.                                                                                                                                                                                                                                                                                                                                   | $f_julday2date(map_val) where the `map_val`={"item1": "60","item2": "120","item3": "180"} and the output is {'item2': '20230430', 'item1': '20230301', 'item3': '20230629'}.                                                                                                                                                                                                                                                                                    | Map\<String, String>              
| `addsecs`       | String amaTime, String secs                     | The `amaTime` is an AMA timestamp format. The AMA time format is YYMMDDHHMISST where T is tenths of a second. Secs is the number of seconds to add. This method will add the number of seconds to an AMA formatted timestamp and returns the result in `amatime` time format.                                                                                                                                                                                                                              | $f_addSeconds('2308111234561','20') and the output is 2308111235161.                                                                                                                                                                                                                                                                                                                                                                                            | String              
| `amatime2epoch` | String amaTime                                  | An AMA timestamp format. The AMA time format is YYMMDDHHMISST where T is tenths of a second. This method converts the AMA timestamp format into the number of seconds since the Epoch (1 January 1970 00:00 UTC).                                                                                                                                                                                                                                                                                          | $f_time2Epoch('2308111234561') the output is 1691757296.                                                                                                                                                                                                                                                                                                                                                                                                        | Long                
| `amatime2epoch` | List\<String> amaTime                           | Accepts the list of String and an AMA timestamp format. The AMA time format is YYMMDDHHMISST where T is tenths of a second. For the list of String, this method converts the AMA timestamp format into the number of seconds since the Epoch (1 January 1970 00:00 UTC).                                                                                                                                                                                                                                   | $f_time2Epoch(array_val) where the `array_val`=["2308111234561""2308121234562","2308131234563"] and the output is [1691737496, 1691823896, 1691910296].                                                                                                                                                                                                                                                                                                         | List\<Long>                
| `amatime2epoch` | Map\<String, String> amaTime                    | Accepts the map of String and an AMA timestamp format. The AMA time format is YYMMDDHHMISST where T is tenths of a second. For the map of String, this method converts the AMA timestamp format into the number of seconds since the Epoch (1 January 1970 00:00 UTC).                                                                                                                                                                                                                                     | $f_time2Epoch(map_val) where the `map_val`={"item1": "2308111234561","item2": "2308121234562","item3": "2308131234563"} and the output is {'item2': 1691823896, 'item1': 1691737496, 'item3': 1691910296}.                                                                                                                                                                                                                                                      | Map\<String, Long>                
| `amaepoch2time` | String seconds                                  | String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. This method converts a time in seconds since the Epoch (1 January 1970 00:00 UTC) into an AMA timestamp format.                                                                                                                                                                                                                                                                      | $f_epoch2Time('1697040572') the output is 2310111609320.                                                                                                                                                                                                                                                                                                                                                                                                        | String              
| `amaepoch2time` | List\<String> seconds                           | Accepts the list of String and each String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. For the list of String, this method converts a time in seconds since the Epoch (1 January 1970 00:00 UTC) into an AMA timestamp format.                                                                                                                                                                                                          | $f_epoch2Time(array_val) where the `array_val`=["1634123456","1634127890","1634131234"] and the output is ['2110131640560', '2110131754500', '2110131850340'].                                                                                                                                                                                                                                                                                                  | List\<String>              
| `amaepoch2time` | Map\<String, String> seconds                    | Accepts the map of String and each String seconds is the number of seconds since the Epoch. If this argument is not specified, the current date is used. For the map of String, this method converts a time in seconds since the Epoch (1 January 1970 00:00 UTC) into an AMA timestamp format.                                                                                                                                                                                                            | $f_epoch2Time(map_val) where the `map_val`={"item1": "1634123456","item2": "1634127890","item3": "1634131234"} and the output is {'item2': '2110131754500', 'item1': '2110131640560', 'item3': '2110131850340'}.                                                                                                                                                                                                                                                | Map\<String, String>              
| `amatimediff`   | String time1, String time2                      | The String time1 and String time2 are in AMA timestamps format. The AMA time format is YYMMDDHHMISST where T is tenths of a second. This method gets the difference between two AMA timestamps format in seconds.                                                                                                                                                                                                                                                                                          | $f_timeDiff('2308111234561','2308111235161') and the output is 20 seconds.                                                                                                                                                                                                                                                                                                                                                                                      | Long                

### Using Built-in Function from JS Custom Functions

To use a built-in function from your custom JS code, you need to import the built-in Java class as follows:

**Note:** JavaScript does not support function overloading. If there is a need for overloaded buil-tin function to be called in the same JS, then one function can be defined in  to call different overloaded functions based on parameters.

``` js
    var result = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')
    
    function getDate() {
        return result.getDate();
    }
    
    function getLocalTime() {
        return result.getLocalTime();
    }
    
    function getLocalMkTime(date) {
        return result.getLocalMkTime(date);
    }
    
    function getLocalMkTimeWithInput(date,input) {
        return result.getLocalMkTime(date,input)
    }
    
    function getLocalMkTimeWithTimeZone(date,time,timezone) {
        return result.getLocalMkTime(date,time,timezone)
    }
    
    function getGMDate() {
        return result.getGMDate();
    }
    
    function getGMTime() {
        return result.getGMTime();
    }
    
    function getUnixTime() {
        return result.getUnixTime();
    }
    
    function strfTime(seconds){
        return result.strfTime(seconds);
    }
    
    function getTimeOfDay() {
        return result.getTimeOfDay();
    }
    
    function setTimeZone(timezone) {
        return result.setTimeZone(timezone);
    }
    
    function date2julday(date) {
        return result.date2julday(date);
    }
    
    function julday2date(days) {
        return result.julday2date(days);
    }
    
    function addSeconds(amaTime,secs) {
        return result.addSeconds(amaTime,secs);
    }
    
    function epoch2Time(seconds) {
        return result.epoch2Time(seconds);
    }
    
    function time2Epoch(amaTime) {
        return result.time2Epoch(amaTime);
    }
    
    function timeDiff(inputTime,inputTime2) {
        return result.timeDiff(inputTime,inputTime2)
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
        - source: $f_getDate(dateseconds)
          target: date
        - source: getLocalTime(localtimezonehandle)
          target: localtime
        - source: $f_getLocalMkTime(localmktimedate,localmktime)
          target: localmktime
        - source: getGMDate()
          target: gmdate
        - source: getGMTime()
          target: gmtime
        - source: getUnixTime()
          target: unixtime
        - source: getTimeOfDay()
          target: gettimeofday
        - source: strfTime(strfseconds)
          target: strftime
        - source: $f_setTimeZone('GMT')
          target: timezone
        - source: $f_date2julday(date2julday)
          target: date2julday
        - source: julday2date(julday2date)
          target: julday2date
        - source: addSeconds(amaTime,addSeconds)
          target: amaTime
```

The streamer yaml file supports built-in functions at source and hook point. The function that starts with "`$f_`" is the built-in Java function.
The function starts with the function name as the custom built-in function invoked by the JavaScript engine. The input and output Avro schemas files are provided.

The output Avro schema contains the get time of day as list of long arrays and `strfttime` is the map of fields.

``` 
    input avsc
    {
      "type": "record",
      "name": "User",
      "namespace": "com.avro.mapper",
      "fields": [
        {
          "name": "dateseconds",
          "type": "string"
        },
          {
          "name": "datetimezonehandle",
          "type": "string"
        },
        {
          "name": "localtimeseconds",
          "type": "string"
        },
        {
          "name": "localtimezonehandle",
          "type": "string"
        },
        {
          "name": "localmktimedate",
          "type": "string"
        },
        {
          "name": "localmktime",
          "type": "string"
        },
        {
          "name": "localmktimezonehandle",
          "type": "string"
        },
        {
          "name": "strfseconds",
          "type": "string"
        },
        {
          "name": "date2julday",
          "type": "string"
        },
        {
          "name": "julday2date",
          "type": "string"
        },
        {
          "name": "amaTime",
          "type": "string"
        },
        {
          "name": "addSeconds",
          "type": "string"
        }
      ]
    }
```

```
    output avsc
    {
      "namespace": "com.avro.mapper",
      "type": "record",
      "name": "OutputUser",
      "fields": [
        {
          "name": "date",
          "type": "string"
        },
        {
          "name": "localtime",
          "type": "string"
        },
        {
          "name": "localmktime",
          "type": "long"
        },
        {
          "name": "gmdate",
          "type": "string"
        },
        {
          "name": "gmtime",
          "type": "string"
        },
        {
          "name": "unixtime",
          "type": "long"
        },
        {
          "name": "gettimeofday",
          "type": {
            "type": "array",
            "items": "long"
          }
        },
        {
          "name": "strftime",
          "type": {
            "type": "map",
            "values": {
              "type": "string",
              "name": "strftimefields",
              "fields": [
                {
                  "name": "dayName",
                  "type": "string"
                },
                {
                  "name": "monthName",
                  "type": "string"
                },
                {
                  "name": "year",
                  "type": "string"
                },
                {
                  "name": "month",
                  "type": "string"
                },
                {
                  "name": "day",
                  "type": "string"
                },
                {
                  "name": "hour",
                  "type": "string"
                },
                {
                  "name": "minute",
                  "type": "string"
                },
                {
                  "name": "second",
                  "type": "string"
                }
              ]
            }
          }
        },
        {
          "name": "timezone",
          "type": "boolean"
        },
        {
          "name": "date2julday",
          "type": "int"
        },
        {
          "name": "julday2date",
          "type": "string"
        },
        {
          "name": "amaTime",
          "type": "string"
        }
      ]
    }
```
