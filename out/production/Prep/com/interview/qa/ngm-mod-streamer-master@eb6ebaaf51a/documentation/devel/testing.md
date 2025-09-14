# Testing

## Using local docker container

1. Package the application

```bash
mvn clean package
```

2. Create the kafka cluster

```bash
./scripts/startKafka.sh
```

3. Create topics

```bash
./scripts/createTopics.sh
```

4. Start Streamer

Using the start streamer script will use the streamer.yaml inside `etc/default`. If you need to create a new use case, or use other created, you can use the folder name as parameter. So for using the `streamer.yaml` inside `etc/correlation`, execute `./scripts/startStreams.sh correlation`.

```bash
./scripts/startStreams.sh
```

5. Injecting data

```bash
./scripts/send-input.sh correlation
```

## Inject data using Schema Registry

Execute the following line inside the schema registry pod.

```sh
$ kafka-avro-console-producer --broker-list localhost:9092 --topic streams-input --property value.schema="`cat etc/input.avsc`"
{"f1":"E","f2":"B","v1":1,"v2":2,"r1":1,"s1":2,"t1":1582838760000}
{"f1":"E","f2":"B","v1":1,"v2":2,"r1":1,"s1":3,"t1":1582838760000}
{"f1":"D","f2":"B","v1":1,"v2":2,"r1":1,"s1":2,"t1":1582838760000}
{"f1":"C","f2":"B","v1":1,"v2":2,"r1":1,"s1":2,"t1":1582838760000}
{"f1":"C","f2":"B","v1":1,"v2":2,"r1":1,"s1":3,"t1":1582838760000}
{"f1":"C","f2":"B","v1":1,"v2":2,"r1":0,"s1":1,"t1":1582838760000}
{"f1":"C","f2":"B","v1":1,"v2":2,"r1":1,"s1":4,"t1":1582838760000}
{"f1":"C","f2":"B","v1":1,"v2":2,"r1":2,"s1":6,"t1":1582838760000}
{"f1":"C","f2":"B","v1":1,"v2":2,"r1":1,"s1":5,"t1":1582838760000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":1,"s1":2,"t1":1582838880000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":1,"s1":3,"t1":1582838940000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":0,"s1":1,"t1":1582839000000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":1,"s1":4,"t1":1582839120000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":2,"s1":8,"t1":1582839360000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":1,"s1":6,"t1":1582839420000}
{"f1":"F","f2":"B","v1":1,"v2":2,"r1":1,"s1":5,"t1":1582839660000}
{"f1":"E","f2":"B","v1":1,"v2":2,"r1":1,"s1":2,"t1":1582839720000}
{"f1":"E","f2":"B","v1":1,"v2":2,"r1":1,"s1":3,"t1":1582840080000}
```
Timestamp | Date/Time/Zone
--- | ---
1582838760000 | Thursday, February 27, 2020 9:26:00 PM GMT
1582838880000 | Thursday, February 27, 2020 9:28:00 PM GMT
1582838940000 | Thursday, February 27, 2020 9:29:00 PM GMT
1582839000000 | Thursday, February 27, 2020 9:30:00 PM GMT
1582839120000 | Thursday, February 27, 2020 9:32:00 PM GMT
1582839360000 | Thursday, February 27, 2020 9:36:00 PM GMT
1582839420000 | Thursday, February 27, 2020 9:37:00 PM GMT
1582839660000 | Thursday, February 27, 2020 9:41:00 PM GMT
1582839720000 | Thursday, February 27, 2020 9:42:00 PM GMT
1582840080000 | Thursday, February 27, 2020 9:48:00 PM GMT

On a separate console, run this:
```sh
$ kafka-avro-console-consumer --from-beginning --bootstrap-server localhost:9092 --topic streams-output --property print.key=true --key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
```
Session aggr
```
{2020-02-27T21:26:00,{C}}       {"f1":{"string":"C"},"f2":{"string":"B"},"v1":{"int":6},"v2":{"int":12},"s1_max":{"int":6},"s1_min":{"int":1},"b1":{"string":"C|B|6|12;"}}
{2020-02-27T21:26:00,{D}}       {"f1":{"string":"D"},"f2":{"string":"B"},"v1":{"int":1},"v2":{"int":2},"s1_max":{"int":2},"s1_min":{"int":2},"b1":{"string":"D|B|1|2;"}}
{2020-02-27T21:26:00,{E}}       {"f1":{"string":"E"},"f2":{"string":"B"},"v1":{"int":4},"v2":{"int":8},"s1_max":{"int":3},"s1_min":{"int":2},"b1":{"string":"E|B|4|8;"}}
{2020-02-27T21:30:00,{F}}       {"f1":{"string":"F"},"f2":{"string":"B"},"v1":{"int":7},"v2":{"int":14},"s1_max":{"int":8},"s1_min":{"int":1},"b1":{"string":"F|B|7|14;"}}
```
Time aggr
```
{2020-02-27T21:25:00,{C}}       {"f1":{"string":"C"},"f2":{"string":"B"},"v1":{"int":6},"v2":{"int":12},"s1_max":{"int":6},"s1_min":{"int":1},"b1":{"string":"C|B|6|12;"}}
{2020-02-27T21:25:00,{D}}       {"f1":{"string":"D"},"f2":{"string":"B"},"v1":{"int":1},"v2":{"int":2},"s1_max":{"int":2},"s1_min":{"int":2},"b1":{"string":"D|B|1|2;"}}
{2020-02-27T21:25:00,{E}}       {"f1":{"string":"E"},"f2":{"string":"B"},"v1":{"int":2},"v2":{"int":4},"s1_max":{"int":3},"s1_min":{"int":2},"b1":{"string":"E|B|2|4;"}}
{2020-02-27T21:25:00,{F}}       {"f1":{"string":"F"},"f2":{"string":"B"},"v1":{"int":2},"v2":{"int":4},"s1_max":{"int":3},"s1_min":{"int":2},"b1":{"string":"F|B|2|4;"}}
{2020-02-27T21:30:00,{F}}       {"f1":{"string":"F"},"f2":{"string":"B"},"v1":{"int":2},"v2":{"int":4},"s1_max":{"int":4},"s1_min":{"int":1},"b1":{"string":"F|B|2|4;"}}
{2020-02-27T21:35:00,{F}}       {"f1":{"string":"F"},"f2":{"string":"B"},"v1":{"int":2},"v2":{"int":4},"s1_max":{"int":8},"s1_min":{"int":6},"b1":{"string":"F|B|2|4;"}}
{2020-02-27T21:40:00,{E}}       {"f1":{"string":"E"},"f2":{"string":"B"},"v1":{"int":1},"v2":{"int":2},"s1_max":{"int":2},"s1_min":{"int":2},"b1":{"string":"E|B|1|2;"}}
{2020-02-27T21:40:00,{F}}       {"f1":{"string":"F"},"f2":{"string":"B"},"v1":{"int":1},"v2":{"int":2},"s1_max":{"int":5},"s1_min":{"int":5},"b1":{"string":"F|B|1|2;"}}
{2020-02-27T21:45:00,{E}}       {"f1":{"string":"E"},"f2":{"string":"B"},"v1":{"int":1},"v2":{"int":2},"s1_max":{"int":3},"s1_min":{"int":3},"b1":{"string":"E|B|1|2;"}}
```
