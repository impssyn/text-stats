FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode -ntp package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/text-stats.jar .
ARG VERSION=dev
ENV APP_VERSION=$VERSION
EXPOSE 8080
USER nobody
ENTRYPOINT ["java", "-jar", "/app/text-stats.jar"]
