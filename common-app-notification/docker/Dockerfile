FROM eclipse-temurin:21-jdk-alpine
COPY ../build/libs/*.jar /app.jar
ENTRYPOINT ["java","-Dspring.profiles.active=prod","-Dserver.port=7530","-jar","/app.jar"]
# Befor the first use create shared network
# docker network create alert-send-shared

# first build/copy common-app jar
# Copy-Item common-app-notification\build\libs\common-app-notification-1.1.0-SNAPSHOT.jar common-app-notification\docker\build\libs\

# build Docker image:
# cd common-app-notification\docker
## Use --platform linux/arm64 in only linux
# docker build --platform linux/amd64,linux/arm64 -t alert-send:v1.0.0 .
# docker build --platform linux/arm64 -t alert-send:v1.1.0 common-app-notification\docker
# export Docker image:
# docker save -o alert-send.tar alert-send:v1.0.0
# docker save -o common-app-notification\docker\alert-send-v1.1.0.tar alert-send:v1.1.0
# import docker image: (note docker save requires docker load. Docker export on the other hand requires docker import
# docker load < alert-send.tar