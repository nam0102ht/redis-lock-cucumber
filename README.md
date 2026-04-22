# Redis Lock Demo

Small Spring Boot demo for a Redis-backed lock using `SET NX PX` for acquisition
and a Lua compare-and-delete script for owner-safe release.

## Run unit tests

```bash
./gradlew unitTest
```

This is the fast path and does not start Docker Compose.

## Run black-box behavior tests

The `blackboxTest` task starts Redis through Docker Compose with
`com.avast.gradle.docker-compose` and passes the mapped Redis host and port to
Spring Boot as `redis.host` and `redis.tcp.6379`.

```bash
./gradlew blackboxTest
```

Docker must be running before the test task starts.

## Run all verification

```bash
./gradlew check
```

This runs both unit tests and black-box tests.

## Run PMD

```bash
./gradlew pmdMain pmdTest
```

## Build the Docker image

```bash
./gradlew bootJar
docker build --build-arg JAR_FILE="build/libs/*.jar" --tag redis-lock:local .
```

## Run Redis manually

```bash
docker compose up -d redis
./gradlew blackboxTest -x composeUp -x composeDown
docker compose down
```

The manual mode is useful when iterating quickly while keeping Redis in the
background.
