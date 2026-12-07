#!/usr/bin/env bash
# Starts the whole backend locally, in dependency order. Logs go to ./logs/<service>.log
# Prerequisites: mvn clean install ; Axon Server running ; .env with OPENAI_API_KEY for the chat-bot.
cd "$(dirname "$0")/.." || exit 1
mkdir -p logs
[ -f .env ] && set -a && . ./.env && set +a

wait_up() { # name port
  printf "  waiting for %s" "$1"
  for _ in $(seq 1 60); do
    curl -s "localhost:$2/actuator/health" | grep -q '"UP"' && { echo " -> UP"; return; }
    printf "."; sleep 2
  done
  echo " -> TIMEOUT (see logs/$1.log)"
}
start() { # name port
  [ -f "$1/target/$1-1.0.0.jar" ] || { echo "skip $1 (not built)"; return; }
  echo "starting $1 on :$2"
  nohup java -jar "$1/target/$1-1.0.0.jar" > "logs/$1.log" 2>&1 &
  echo $! > "logs/$1.pid"
  wait_up "$1" "$2"
}

docker start axonserver >/dev/null 2>&1 || docker run -d --name axonserver -p 8024:8024 -p 8124:8124 \
  -e AXONIQ_AXONSERVER_STANDALONE=true axoniq/axonserver >/dev/null
start discovery-service 8761
start config-service 9999
start beneficiary-service 8081
start transfer-service 8082
start chat-bot-service 8085
start gateway-service 8888
