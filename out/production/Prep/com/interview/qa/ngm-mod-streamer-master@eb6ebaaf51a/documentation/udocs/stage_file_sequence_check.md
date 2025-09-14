# File Sequence Check Stage

The File Sequence Check stage allows you to keep track of the sequence of the files received by the streamer. When you activate the File Sequence Check stage on the streamer, the following functionalities are enabled:

* Enables checking of the file sequence for any file type or source connector.
* The file sequence number embedded in the filename is used to check the file sequence.
* The following file sequence rollover or reset modes are supported:
  * Daily file sequence rollover.
  * Maximum file sequence rollover.
* A daily file sequence rollover is not considered abnormal and will not be flagged as an issue.
* The maximum file sequence rollover is not considered abnormal and will not be flagged as an issue.
* When a missing file sequence is detected, a WARNING is logged in the file sequence.
* A grace period is supported to avoid generating a missing file sequence log when the files received are out of order.
* Checking of the file sequence that applies to the source connectors is run either on the process, MFT, or process with MFT mode.

**Note:** The file sequence begins with "1". You must configure the Input Topics for the streamer to the deque topics of the source connector. It is essential to execute the File Sequence Check stage and allows the Streamer to pick the filename to which sequencing is to be applied.

**streamer.yaml**

``` yaml
bootstrapServers: odfhost1:9092
schemaRegistryUrl: http://odfhost1:8081
inputTopics: 
    - connect-deque-4
	.
	.
	- <deque topic>
outputTopic: streams-output-new-two
appId: ngm_streamer_APP
stateDir: /tmp/kafka-streams
inputPayload: json
inputJsonSchema: "{\"type\": \"object\", \"properties\": { \"inputFile\": { \"type\": \"string\" }, \"processingFlag\": { \"type\": \"string\" } }, \"required\": [ \"inputFile\", \"processingFlag\" ] }"
topology:
  - stage: FileSequenceCheck
    config:
      fileSequenceRollover:
          - "connect-deque-4:max-sequence"
      fileSequenceRolloverMaxCount: 
          - "connect-deque-4:4"
      fileSequenceGracePeriod: 
          - "connect-deque-4:2m"
      fileSequencePattern:
          - "connect-deque-4:\\d+"
      successDestination: success-topic     
```

## File Sequence Check Stage Properties

**Note:** The values set for the FileSequenceCheck stage properties must follow the pattern below:

```	
<deque.topic>:<accepted value>
```


The following properties are all mapped per the deque topic. If the streamer listens to multiple input topics, the file sequence is maintained for each input topic.
If you do not map the values to the deque topic name such as `<deque topic>:<value>`, the file sequencing will be skipped.

### fileSequenceRollover

The following two values are supported in the fileSequenceRollover: 

```
<deque topic>: "max-sequence" - Tells the streamer to consider 'fileSequenceRolloverMaxCount' value as maximum sequence after which rollover is not considered as an anomaly
<deque topic>: "daily" - Tells the streamer to consider 'fileSequenceRolloverMaxCount' value and change in date as maximum sequence after which rollover is not considered as an anomaly
```

### fileSequenceRolloverMaxCount

Set this value to trigger the streamer on when to roll over the count. 
For example, if the value is set to "3", the sequence "1, 2, 3, 1" is considered normal and the sequence "1, 2, 1" is considered abnormal. After the maximum rollover count, the streamer expects to reset its counter and start counting from the beginning:

````
<deque topic>: "4" - Tells the streamer to reset the counter when it receives the file sequence '4' so that it can start from the beginning.
````

### fileSequenceGracePeriod

If the streamer does not receive the file sequences in order. 
For example, "1, 2, 4, 3" where "3" is received after "4" will not be considered abnormal and is defined by the grace period. 
You can set the grace period in minutes, hours, and days. 
For example, 2m/2h/2d. Based on the grace period, the streamer will wait for the missing or out-of-order sequence. Once the grace period is over, the WARNING log is registered and the sequence will be designated as missing.

```
 <deque topic>: "2m" - grace period of 2 minutes
 <deque topic>: "2h" - grace period of 2 hours
 <deque topic>: "2d" - grace period of 2 days
```

### fileSequencePattern

Set this value to enable the streamer to focus on the sequence pattern within the given file name. For example, if the file name in the deque topic displays as "/tmp/openet/tc-1.csv", the `\d+` pattern provided will extract "1".

In another complex  file name example: `ccsrdm56a-westus2-cn01-00-00000002-20210427002102-0001.csv` in which "0001" is the sequence that must be used, the `= [0-9]+(?=\.)'` pattern will extract "0001".

````
<deque topic>:"\\d+" - pattern to extract sequence from a file name
````

**Tip:** To generate the regex, go to the Java Regular Expression Tester page from the Freeformatter website or the RegEx Testing page from the Regex Tester website. 

### successDestination

The topic or the stage that the records will be forwarded after the logic for this stage is completed.  

The syntax for forwarding to a stage is `$s_` followed by the `alias` of the stage where the records will be forwarded to.

```
 successDestination: "output-topic" - the records will be forwarded directly to this topic and skip all downstream processors.
 successDestination: "$s_enrich" - the records will be forwarded to the stage downstream that has the alias set as "enrich", and will skip any downstream processor in between these two stages.
```

**Note:** If forwarding to a stage, it is mandatory to set up `alias` for the stages as well as for all the parent stages and all the child stages.

### errorDestination

Not supported for this stage because there is no error handling logic.