FROM openjdk:24-rc-bookworm
VOLUME /tmp
WORKDIR /app
COPY /build/libs/playground-0.0.1-SNAPSHOT.jar /app/playground.jar
ENTRYPOINT ["java" , "-jar", "playground.jar"]
