# Build the WAR
FROM maven:3.8-openjdk-11 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -q package -DskipTests

# Run it on Payara Micro (Java EE); the WAR name sets the URL path /ReportTipsManagement
FROM payara/micro:5.2022.5
COPY --from=build /app/target/*.war $DEPLOY_DIR/ReportTipsManagement.war
EXPOSE 8080
