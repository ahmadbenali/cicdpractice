FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
# Tests run in the CI test job, not in the image build.
RUN sh mvnw -B package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
