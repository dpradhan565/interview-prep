# How to run a profile?

## Tools

* Visual VM (https://visualvm.github.io/)

## Building

We can run profile by build and deploy in a docker image. Use the scripts `./scripts/startKafka.sh`, `./scripts/createTopics.sh` and `./scripts/startStreams.sh <use case>` to create the enviroment.

The stream is created using this docker compose YAML `docker/streams/docker-compose.yml`.

JMX port is expose in 6668, you can run Visual VM in you local machine, just export 6668 port.

```bash
ssh -L 6668:<VM ip>:6668 <VM user>@<VM ip>
```

### Steps

1. Build and package Streamer
   `mvn clean package`
2. Start Kafka
   `./scripts/startKafka.sh`
3. Create Topics
   `./scripts/createTopics.sh`
4. Start Streams
   `./scripts/startStreams.sh <use case>`
6. Connect VisualVM
7. Start Send records script
   `nohup timeout 60m bash -c "while true; do ./scripts/send-input.sh aggregation; sleep 1; done;" > /dev/null &`
8. Start Timer (1h)
9. Start Sampler (VisualVM) CPU profile

It's important to compare similar profiler sessions. This is why I use a script with timeout and a external timer.

> **(9) Command**
> nohup            -> do not kill the command if ssh sesison is close
> timeout          -> kill in a specific time
> bash -c          -> execute a command
> while true       -> infinite loop
> sleep 1          -> sleep 1 second
> > /dev/null      -> redirect output to /dev/null
