#!/bin/sh
set -eu
TASK_BACKEND_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$TASK_BACKEND_DIR"
mvn -B -DskipTests package
javac --release 17 -cp target/classes -d target/runtime-tools scripts/RuntimeTools.java
java -Xmx64m -cp target/runtime-tools:target/classes RuntimeTools extract target/BiyDaalt_1_1-0.0.1-SNAPSHOT.jar target/runtime
java -Xmx64m -cp target/runtime-tools:target/classes RuntimeTools train target/runtime
