FROM eclipse-temurin:21-jdk-alpine
COPY ../build/libs/*.jar /app.jar
ENTRYPOINT ["java","-Dspring.profiles.active=prod","-Dserver.port=7530","-jar","/app.jar"]
# Befor the first use create shared network
# docker network create alert-send-shared

# build Docker image:
# cd common-app-notification\docker
## Use --platform linux/arm64 in only linux
# docker build --platform linux/amd64,linux/arm64 -t alert-send:v1.0.0 .
# export Docker image:
# docker save -o alert-send.tar alert-send:v1.0.0
# import docker image: (note docker save requires docker load. Docker export on the other hand requires docker import
# docker load < alert-send.tar