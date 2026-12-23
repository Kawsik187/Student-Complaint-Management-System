# syntax=docker/dockerfile:1
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
ADD --checksum=sha256:dd0ce1b55a3ed2080cb70f9c655850cda86c206862310009dcb5e5c95265a5e0 https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.13.2/gson-2.13.2.jar /app/gson.jar
COPY src/GrievanceRedressalApp.java src/GrievanceWebServer.java cloud/*.java ./
RUN mkdir classes && javac -encoding UTF-8 -cp gson.jar -d classes *.java

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/classes ./classes
COPY --from=build --chmod=644 /app/gson.jar ./gson.jar
COPY src/web/index.html src/web/app.js src/web/app.css ./classes/web/
USER 10001
EXPOSE 10000
CMD ["java","-Djava.awt.headless=true","-cp","classes:gson.jar","CloudServer"]
