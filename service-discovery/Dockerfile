FROM openjdk:17-ea-11-jdk-slim
VOLUME /tmp
COPY target/servicediscovery-1.0.jar ServiceDiscovery.jar
ENTRYPOINT ["java","-jar","ServiceDiscovery.jar"]