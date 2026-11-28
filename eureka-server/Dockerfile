FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY . .
RUN mvn -s .mvn/settings.xml -B -ntp -pl eureka-server -am -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/eureka-server/target/eureka-server-1.0.0.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xms64m -Xmx512m -XX:+UseContainerSupport"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
