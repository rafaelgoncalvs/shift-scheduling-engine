# Quickstart: Spring Boot Application Skeleton

**Feature**: `001-rest-api-skeleton`
**Date**: 2026-05-12

## Prerequisites

- Java 21 or later (verify: `java -version`)
- Maven 3.8 or later (verify: `mvn -version`)

## Build

```bash
mvn clean package -DskipTests
```

Expected output: `BUILD SUCCESS`

## Run

```bash
mvn spring-boot:run
```

Or, after building:

```bash
java -jar target/sse-0.0.1-SNAPSHOT.jar
```

## Verify

The application is running when you see output similar to:

```
Started SSEApplication in X.XXX seconds
```

No endpoints are available in this skeleton phase. The application starts and idles.

## Run Tests

```bash
mvn test
```

The context load test (`ShiftSchedulerApplicationTests`) should pass, confirming
the Spring application context initialises without errors.

Expected output: `BUILD SUCCESS` with 1 test passed.

## Stop

`Ctrl+C` in the terminal running the application.
