FROM maven

WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY application.properties.docker ./application.properties

CMD ["mvn", "spring-boot:run"]
