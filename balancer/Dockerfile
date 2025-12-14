FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the already-built jar
COPY target/tcp-loadbalancer-*.jar app.jar

EXPOSE 9000
ENTRYPOINT ["java", "-jar", "app.jar"]
