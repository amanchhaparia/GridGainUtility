#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"
JAR_PATH="$SCRIPT_DIR/jmx-exporter/jmx_prometheus_javaagent-1.0.1.jar"
CONFIG_PATH="$SCRIPT_DIR/jmx-exporter/gridgain-jmx-exporter.yml"
JVM_CONFIG_PATH="$PROJECT_ROOT/.mvn/jvm.config"
JMX_EXPORTER_PORT="${JMX_EXPORTER_PORT:-9404}"

if [[ ! -f "$JAR_PATH" ]]; then
  echo "Missing $JAR_PATH"
  echo "Run ./monitoring/download-jmx-exporter.sh first."
  exit 1
fi

if [[ ! -f "$JVM_CONFIG_PATH" ]]; then
  echo "Missing $JVM_CONFIG_PATH"
  exit 1
fi

GRIDGAIN_JVM_ARGS="$(xargs < "$JVM_CONFIG_PATH")"
APP_JVM_ARGS="$GRIDGAIN_JVM_ARGS -javaagent:$JAR_PATH=$JMX_EXPORTER_PORT:$CONFIG_PATH"

cd "$PROJECT_ROOT"
exec ./mvnw spring-boot:run \
  "-Dspring-boot.run.jvmArguments=$APP_JVM_ARGS" \
  "$@"
