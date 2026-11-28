FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY . .
RUN mvn -s .mvn/settings.xml -B -ntp -pl booking-service -am -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/booking-service/target/booking-service-1.0.0.jar app.jar
COPY --from=build /workspace/deploy/render-entrypoint.sh /app/render-entrypoint.sh
ENV JAVA_TOOL_OPTIONS="-Xms64m -Xmx512m -XX:+UseContainerSupport"
ENTRYPOINT ["sh", "/app/render-entrypoint.sh"]
