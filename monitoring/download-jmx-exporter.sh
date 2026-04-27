#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
JAR_DIR="$SCRIPT_DIR/jmx-exporter"
JAR_NAME="jmx_prometheus_javaagent-1.0.1.jar"
JAR_PATH="$JAR_DIR/$JAR_NAME"

mkdir -p "$JAR_DIR"

if [[ -f "$JAR_PATH" ]]; then
  echo "JMX exporter already present at $JAR_PATH"
  exit 0
fi

curl -fL \
  "https://repo.maven.apache.org/maven2/io/prometheus/jmx/jmx_prometheus_javaagent/1.0.1/$JAR_NAME" \
  -o "$JAR_PATH"

echo "Downloaded $JAR_PATH"
