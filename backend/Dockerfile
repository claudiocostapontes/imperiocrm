FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY imperio-crm/pom.xml .
RUN mvn dependency:go-offline -B
COPY imperio-crm/src ./src
RUN mvn package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S imperio && adduser -S imperio -G imperio
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
USER imperio
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-XX:+UseZGC", "-XX:ZCollectionInterval=30", "-XX:ZFragmentationLimit=10", "-jar", "app.jar"]
