FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -B test
RUN sed -i 's|<artifactId>h2</artifactId><scope>test</scope>|<artifactId>h2</artifactId><scope>runtime</scope>|' pom.xml && mvn -B -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/cloudguard-0.1.0-SNAPSHOT.jar app.jar
RUN mkdir /app/cloudguard-data && chown -R 10001:10001 /app
USER 10001
ENV SERVER_ADDRESS=0.0.0.0 SERVER_PORT=8080 CLOUDGUARD_DB_URL="jdbc:h2:mem:cloudguard;MODE=MySQL;DB_CLOSE_DELAY=-1" CLOUDGUARD_DB_USER=sa CLOUDGUARD_DB_PASSWORD="" CLOUDGUARD_SCHEDULE_ENABLED=false SERVER_SERVLET_SESSION_COOKIE_SECURE=true SERVER_FORWARD_HEADERS_STRATEGY=framework
EXPOSE 8080
CMD ["sh","-c","export CLOUDGUARD_STORAGE_KEY=$(head -c 32 /dev/urandom | base64); exec java -XX:MaxRAMPercentage=60 -jar app.jar"]
