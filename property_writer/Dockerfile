FROM gradle:9.3.0-jdk25  AS builder
WORKDIR /property_writer
COPY . .
RUN gradle build -x test

FROM eclipse-temurin:25-jre

RUN addgroup --system --gid 1001 appuser && adduser --system --uid 1001 --gid 1001 appuser
USER 1001
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+UseStringDeduplication -XX:+ExitOnOutOfMemoryError -Xshare:on"
COPY --from=builder /property_writer/build/libs/property_writer-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT exec java $JAVA_OPTS -jar /app.jar
