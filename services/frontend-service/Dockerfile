# Build the WAR
FROM maven:3.8-openjdk-11 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -q package -DskipTests

# Run it on Tomcat 9; the WAR name sets the URL path /FrontendMicroservice
FROM tomcat:9.0-jdk11-temurin
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/FrontendMicroservice.war
EXPOSE 8080
