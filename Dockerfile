## Dockerfile for Complaint Management System for Students
# Builds and runs the embedded Java web server

FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

# Copy source and libs
COPY src/ ./src/
COPY lib/ ./lib/

# Compile sources
RUN mkdir -p classes
RUN javac -encoding UTF-8 -cp ".:lib/*" -d classes $(find src -name "*.java")

# Runtime image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/classes ./classes
COPY src/web ./classes/web
COPY lib ./lib

ENV DB_PATH=/data/grievance.db
EXPOSE 8080

RUN mkdir -p /data
VOLUME ["/data"]

CMD ["sh", "-c", "java -cp \"classes:lib/*\" GrievanceWebServer"]
