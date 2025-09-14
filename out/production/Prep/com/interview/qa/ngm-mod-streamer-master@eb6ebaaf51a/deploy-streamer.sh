#!/usr/bin/bash

set -eu

example () {
  echo -e "Example:"
  echo -e "\t$0\n"
}

usage () {
  echo -e "Usage: $0"
  echo -e "Package and deploy streamer project to local kafka\n"
  example
  echo -e "Operation:"
  echo -e "\t-h, --help   Prints this help"
}

error () {
  echo >&2 "deploy-streamer:" "$@"
  echo "Try '$0 --help' or '$0 -h' for more information"
  exit 1
}

readPomTag () {
  local depth=0

  while IFS= read -r line; do

    # Disregard top xml tag and comment tags
    if [[ $line =~ \<?xml[[:blank:]].*\> || $line =~ \<!--.*--\> ]]; then
      continue
    fi

    # Extract the value of the tag trimmed
    if [[ $line =~ \<$2\> ]] && ((depth == 1)); then
      sed -n "s/<$2>\(.*\)<\/$2>/\1/p" <<< "$line" | xargs echo
      return
    fi

    # Set the xml tag depth
    if [[ ! $line =~ \<.+\>.*\<.+\> ]]; then
      if [[ $line =~ \<\/.+\> ]]; then
        depth=$((depth-1))
      elif [[ $line =~ \<.+\> ]]; then
        depth=$((depth+1))
      fi
    fi
    #echo "[$depth] $line"

  done < "$1"
}

require_params_set () {
  local msg="has not been set. Please check pom.xml format."
  if [[ -z "$version" ]]; then
    echo "version $msg"
    exit 1
  fi
}

remove_tmp () {
  local tmp_dir="/tmp/kafka-streams"
  if [[ -d "$tmp_dir" ]]; then
    sudo rm -rv "$tmp_dir"
  fi
}

stop_service () {
  sudo systemctl stop "$system_service"
}

start_service () {
  sudo systemctl start "$system_service"
}

package () {
  mvn clean package
}

prepare () {
  sudo rm -rv "$streamer_dir/app-bundles"
}

deploy () {
  sudo tar -C "$streamer_dir" --strip-components=4 \
  -xzvf package/target/streamer-package-"$version"-bundles.tar.gz \
  opt/deploy/SBA/bundles
}

check_file () {
  if [[ ! -f "$1" ]]; then
    error "File $1 could not be found in the current directory"
  fi
}

# Show help
if [[ $# -gt 0 ]]; then
  if [[ $1 == "-h" || $1 == "--help" ]]; then
    usage; exit
  else
    error "$0 does not support any argument"
  fi
fi

## Execute script
pom='pom.xml'
streamer_dir='/home/openet/streamer/bundles'
system_service='odf-streamer'

# Preconditions
check_file $pom
version=$(readPomTag $pom 'version')
require_params_set
remove_tmp

## Actions
set -x
stop_service
package
prepare
deploy
start_service

# Result
cat <<EOF

------------------------------------------------------------------------
 DEPLOY STREAMER SUCCESS
------------------------------------------------------------------------
EOF
