#!/bin/bash
KAFKA_BROKER=${KAFKA_BROKER:-localhost:9092}

for topic in trade.submitted trade.reserved trade.confirmed trade.failed price.updates audit.events; do
  kafka-topics --bootstrap-server "$KAFKA_BROKER" --create --if-not-exists \
    --topic "$topic" --partitions 3 --replication-factor 1
  echo "Created topic: $topic"
done
