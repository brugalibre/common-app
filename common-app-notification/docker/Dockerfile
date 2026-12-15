# JRE instead of JDK: a smaller image with fewer packages. Build with --pull, otherwise
# an old cached base image is used
FROM eclipse-temurin:21-jre-alpine
# the base image often lags behind the Alpine fixes (OpenSSL, busybox)
RUN apk upgrade --no-cache
# runs as uid 10001, the log folder on the host has to be writable for it
RUN addgroup -S -g 10001 alert-send && adduser -S -D -H -u 10001 -G alert-send alert-send \
    && install -d -o 10001 -g 10001 /logs
COPY ../build/libs/*.jar /app.jar
USER 10001:10001
ENTRYPOINT ["java","-Dspring.profiles.active=prod","-Dserver.port=7530","-jar","/app.jar"]
# Befor the first use create shared network
# docker network create alert-send

# first build/copy common-app jar
# Copy-Item common-app-notification\build\libs\common-app-notification-1.1.0-SNAPSHOT.jar common-app-notification\docker\build\libs\

# build Docker image:
# cd common-app-notification\docker
## Use --platform linux/arm64 in only linux
# docker build --platform linux/amd64,linux/arm64 -t alert-send:v1.0.0 .
# docker build --pull --platform linux/arm64 -t alert-send:v1.3.0 common-app-notification\docker
# export Docker image:
# docker save -o alert-send.tar alert-send:v1.0.0
# docker save -o common-app-notification\docker\alert-send-v1.3.0.tar alert-send:v1.3.0
# import docker image: (note docker save requires docker load. Docker export on the other hand requires docker import
# docker load < alert-send.tar