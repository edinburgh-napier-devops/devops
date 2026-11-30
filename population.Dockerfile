FROM amazoncorretto:26
COPY population/target/population.jar /tmp/
WORKDIR /tmp
ENTRYPOINT ["java", "-jar", "population.jar"]