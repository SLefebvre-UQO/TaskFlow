FROM eclipse-temurin:27.0.1.1_4-jre-resolute

WORKDIR /app

COPY target/taskflow-1.2.0-SNAPSHOT.jar /app/taskflow.jar

ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "/app/taskflow.jar"]
