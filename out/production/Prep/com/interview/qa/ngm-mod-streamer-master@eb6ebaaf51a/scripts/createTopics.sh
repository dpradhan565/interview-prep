#!/bin/bash

docker exec kafka kafka-topics --create --zookeeper zookeeper:2181 --if-not-exists --replication-factor 1 --partitions 6 --topic streams-input
docker exec kafka kafka-topics --create --zookeeper zookeeper:2181 --if-not-exists --replication-factor 1 --partitions 6 --topic streams-output
docker exec kafka kafka-topics --create --zookeeper zookeeper:2181 --if-not-exists --replication-factor 1 --partitions 6 --topic streams-resequencing-store-repartition
docker exec kafka kafka-topics --create --zookeeper zookeeper:2181 --if-not-exists --replication-factor 1 --partitions 6 --topic streams-aggregate-store-repartition
docker exec kafka kafka-topics --create --zookeeper zookeeper:2181 --if-not-exists --replication-factor 1 --partitions 6 --topic streams-report
