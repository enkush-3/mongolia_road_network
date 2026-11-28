#!/bin/sh
set -eu
TASK_BACKEND_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
if [ ! -f "$TASK_BACKEND_DIR/target/runtime/application.jsa" ]; then
    printf '%s\n' 'Run backend/scripts/prepare_runtime.sh first.' >&2
    exit 1
fi
cd "$TASK_BACKEND_DIR/target/runtime"
: "${JAVA_OPTS:=-Xms64m -Xmx256m -XX:+UseSerialGC -XX:+CompactStrings -XX:TieredStopAtLevel=1 -XX:MinHeapFreeRatio=10 -XX:MaxHeapFreeRatio=20 -XX:ActiveProcessorCount=2 -Dspring.backgroundpreinitializer.ignore=true}"
# Java options intentionally split into individual arguments.
exec java $JAVA_OPTS -XX:SharedArchiveFile=application.jsa -jar application.jar --app.dataset.path="${DATASET_PATH:-$TASK_BACKEND_DIR/data/road_graph.bin.gz}" "$@"
