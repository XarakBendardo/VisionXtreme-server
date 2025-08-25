FROM openjdk:17-jdk-slim
ARG JAR_FILE=target/*.jar
ARG APP_ROOT=/etc/vision-xtreme
RUN apt-get update && \
    apt-get install -y --no-install-recommends python3 python3-pip libgl1 libglib2.0-0 git && \
    python3 -m pip install --upgrade pip && \
    rm -rf /var/lib/apt/lists/*
RUN pip install --no-cache-dir ultralytics git+https://github.com/openai/CLIP.git
RUN mkdir -p  \
    ${APP_ROOT}/storage/users \
    ${APP_ROOT}/storage/projects \
    ${APP_ROOT}/storage/tmp \
    ${APP_ROOT}/storage/models \
    ${APP_ROOT}/scripts
COPY ${JAR_FILE} app.jar
COPY src/main/resources/scripts/*.py ${APP_ROOT}/scripts/
WORKDIR /
RUN python3 ${APP_ROOT}/scripts/download_models.py
ENTRYPOINT ["java", "-jar", "/app.jar"]
