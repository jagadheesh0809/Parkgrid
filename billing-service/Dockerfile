FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY . .
RUN mvn -s .mvn/settings.xml -B -ntp -pl billing-service -am -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/billing-service/target/billing-service-1.0.0.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xms64m -Xmx512m -XX:+UseContainerSupport"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
