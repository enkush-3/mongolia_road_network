FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build
COPY pom.xml .
COPY src/main ./src/main
COPY scripts/RuntimeTools.java ./scripts/RuntimeTools.java
RUN mvn -B -Dmaven.test.skip=true clean package \
    && javac --release 17 -cp target/classes -d target/runtime-tools scripts/RuntimeTools.java \
    && java -Xmx64m -cp target/runtime-tools:target/classes RuntimeTools extract target/BiyDaalt_1_1-0.0.1-SNAPSHOT.jar target/runtime

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ENV JAVA_OPTS="-Xms64m -Xmx256m -XX:+UseSerialGC -XX:+CompactStrings -XX:TieredStopAtLevel=1 -XX:MinHeapFreeRatio=10 -XX:MaxHeapFreeRatio=20 -XX:ActiveProcessorCount=2 -Dspring.backgroundpreinitializer.ignore=true" \
    DATASET_PATH="/app/data/road_graph.bin.gz"
COPY --from=builder /build/target/runtime/ /app/
COPY data/road_graph.bin.gz /app/data/road_graph.bin.gz
COPY --from=builder /build/target/runtime-tools/ /tmp/runtime-tools/
RUN java -Xmx64m -cp "/tmp/runtime-tools:/app/application.jar:/app/lib/*" RuntimeTools train /app \
    && rm -rf /tmp/runtime-tools
EXPOSE 5000
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -XX:SharedArchiveFile=/app/application.jsa -jar /app/application.jar"]
