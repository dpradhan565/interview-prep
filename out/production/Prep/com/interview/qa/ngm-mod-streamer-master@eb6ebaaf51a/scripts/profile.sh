#!/bin/bash -e
## Tutoriais https://bell-sw.com/announcements/2022/04/07/how-to-use-perf-to-monitor-java-performance/
if [ -z "$1" ]; then
  echo "Usage: $0 <use case>"
  exit 1
fi

USE_CASE=$1
DURATION_SEC=300

# check if ../FlameGraph exists
# if [ ! -d "../FlameGraph" ]; then
#   git clone https://github.com/brendangregg/FlameGraph.git
# fi
mkdir -p ./profile-sessions
if [ ! -d ./profile-sessions/async-profiler-3.0-linux-x64 ]; then
  echo "Downloading Async-Profiler..."
  cd ./profile-sessions
  curl -L -o async-profiler-3.0-linux-x64.tar.gz https://github.com/async-profiler/async-profiler/releases/download/v3.0/async-profiler-3.0-linux-x64.tar.gz
  tar -xvzf async-profiler-3.0-linux-x64.tar.gz
  cd ..
fi

SESSION_ID="profile-`date +%Y-%m-%d-%H-%M`"
mkdir -p ./profile-sessions/$SESSION_ID

## clean environment
docker exec -u root -it streams rm -f /tmp/perf.data

## Remove all possible used files
docker exec -u root -it streams rm -f /tmp/flamegraph.html \
                                      /tmp/sjk-plus-0.22.jar \
                                      /tmp/recording.jfr \
                                      /tmp/perf.stacks

set +x
timeout ${DURATION_SEC}s bash -c "while true; do ./scripts/send-input.sh $USE_CASE; sleep 0.5; done" > ./profile-sessions/$SESSION_ID/send-input.log 2> ./profile-sessions/$SESSION_ID/send-input.err &
PID=$!
set -x

trap ctrl_c INT

function ctrl_c() {
    sudo kill -9 $PID
    ps -aux | grep send-input | awk '{print $2}' | xargs sudo kill -9
    exit 0
}

## Using perf and perf-map-agent
# docker exec -u root -it streams perf record -F 500 -a -g -- sleep $DURATION_SEC
# docker exec -u root -it streams bash -c "cd /tmp/perf-map-agent/out/ && java -cp attach-main.jar net.virtualvoid.perf.AttachOnce 1 unfoldall"
# docker exec -u root streams perf script > ./profile-sessions/$SESSION_ID/perf.stacks
# cat ./profile-sessions/$SESSION_ID/perf.stacks | ../FlameGraph/stackcollapse-perf.pl --all | grep -v cpu_idle | ../FlameGraph/flamegraph.pl --color=java --hash > kernel.svg

# ## Using only perf
# docker exec -u root -it streams perf record -F 500 -p 1 -ag -o /tmp/perf.data -- sleep $DURATION_SEC 
# docker exec -u root -it streams jcmd 1 Compiler.perfmap
# docker exec -u root streams perf script -i /tmp/perf.data > ./profile-sessions/$SESSION_ID/perf.txt
# ../FlameGraph/stackcollapse-perf.pl < ./profile-sessions/$SESSION_ID/perf.txt > ./profile-sessions/$SESSION_ID/perf.folded
# ../FlameGraph/flamegraph.pl ./profile-sessions/$SESSION_ID/perf.folded > ./profile-sessions/$SESSION_ID/kernel.svg

## Using Java Flight Recorder
# NAME=$(cat /dev/urandom | tr -dc 'a-zA-Z' | fold -w 15 | head -n 1)
# docker exec -u root -it streams jcmd 1 JFR.start name=$NAME settings=profile
# sleep $DURATION_SEC
# docker exec -u root -it streams jcmd 1 JFR.stop name=$NAME filename=/tmp/recording.jfr


## Using async-profiler
## https://github.com/async-profiler/async-profiler
# docker cp ./profile-sessions/converter.jar streams:/tmp/converter.jar
# docker exec -u root -it streams java -cp /tmp/converter.jar jfr2flame --dot --total --alloc --classify --title "Streamer CPU Profile" /tmp/recording.jfr /tmp/flamegraph.html

## Using only Async-Profiler
echo "Profiling..."
docker cp ./profile-sessions/async-profiler-3.0-linux-x64 streams:/tmp/async-profiler-3.0-linux-x64
docker exec streams bash -c "cd /tmp/async-profiler-3.0-linux-x64/bin; ./asprof -d $DURATION_SEC -f /tmp/flamegraph.html 1"

docker cp streams:/tmp/flamegraph.html ./profile-sessions/$SESSION_ID/flamegraph.html


## Using JVM Tools
## https://github.com/aragozin/jvm-tools
# docker cp ./scripts/sjk-plus-0.22.jar streams:/tmp/sjk-plus-0.22.jar

# docker exec -u root -it streams java --add-opens java.base/jdk.internal.perf=ALL-UNNAMED \
#                                      --add-opens jdk.attach/sun.tools.attach=ALL-UNNAMED \
#                                      -Dsjk.breakCage=false -cp /tmp/sjk-plus-0.22.jar \
#                                      org.gridkit.jvmtool.SJK ssa -f /tmp/recording.jfr --flame > jfr.svg