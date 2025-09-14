#!/bin/bash

cp -R certs/ docker/kafka/
(cd docker/kafka && exec docker-compose up -d --build)
