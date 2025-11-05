FROM eclipse-temurin:17-jdk AS builder

WORKDIR /workspace
COPY . .
RUN chmod +x mvnw && ./mvnw -q -DskipTests=true clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /workspace/target/*.jar /app/app.jar
EXPOSE 8080

VOLUME /app/database

ENTRYPOINT ["java", "-jar", "app.jar"]