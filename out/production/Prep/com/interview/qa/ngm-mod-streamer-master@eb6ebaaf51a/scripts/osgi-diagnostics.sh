#!/bin/bash 

rm -rf OsgiDiagnostics_*.txt
docker cp streams:/opt/deploy/SBA/diag/osgi-startup/$(docker exec streams ls /opt/deploy/SBA/diag/osgi-startup/) .


