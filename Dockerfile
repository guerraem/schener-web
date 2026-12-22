# Used by the cloud: nothing here is necessary to develop or run the game on your computer.

# 1. Compile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src/main src/main
RUN mvn -q -B package -DskipTests \
 && java -Djarmode=tools -jar target/schener-web.jar extract --destination app

# 2. Run, for a small machine: 512 MB of memory and a fraction of a processor
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/app .
ENV JAVA_TOOL_OPTIONS="-Xmx256m -Xss512k -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
# Starts once, during the build, to archive the loaded classes: the next starts are much faster.
RUN java -XX:ArchiveClassesAtExit=schener.jsa -Dspring.context.exit=onRefresh -jar schener-web.jar
USER 1000
EXPOSE 8080
CMD ["java", "-XX:SharedArchiveFile=schener.jsa", "-jar", "schener-web.jar"]
