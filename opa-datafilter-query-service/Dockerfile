FROM eclipse-temurin:25-jre-noble

RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

COPY build/libs/*.jar app.jar

EXPOSE 8727

ENTRYPOINT ["java", "-jar", "/app.jar"]
