FROM openjdk:17-jdk-slim
VOLUME /tmp
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
RUN mkdir -p /etc/vision-xtreme/storage/users
RUN mkdir -p /etc/vision-xtreme/storage/projects
RUN mkdir -p /etc/vision-xtreme/storage/tmp
ENTRYPOINT ["java", "-jar", "/app.jar"]
