# Java Code Assignment

[![CI](https://github.com/nerezo/fcs-interview-code-assignment-okanozeren/actions/workflows/ci.yml/badge.svg)](https://github.com/nerezo/fcs-interview-code-assignment-okanozeren/actions/workflows/ci.yml)

This is a short code assignment that explores various aspects of software development, including API implementation, documentation, persistence layer handling, and testing.

## About the assignment

You will find the tasks of this assignment on the [CODE_ASSIGNMENT](CODE_ASSIGNMENT.md) file, and the follow-up questions on [QUESTIONS.md](QUESTIONS.md).

The case study discussion is answered in [CASE_STUDY.md](CASE_STUDY.md) (domain briefing in [BRIEFING.md](BRIEFING.md)).

## About the code base

This is based on https://github.com/quarkusio/quarkus-quickstarts

### Requirements

To compile and run this demo you will need:

- JDK 17+

In addition, you will need either a PostgreSQL database, or Docker to run one.

### Configuring JDK 17+

Make sure that `JAVA_HOME` environment variables has been set, and that a JDK 17+ `java` command is on the path.

## Building the demo

Execute the Maven build on the root of the project:

```sh
./mvnw package
```

## Running the demo

### Live coding with Quarkus

The Maven Quarkus plugin provides a development mode that supports
live coding. To try this out:

```sh
./mvnw quarkus:dev
```

In this mode you can make changes to the code and have the changes immediately applied, by just refreshing your browser.

    Hot reload works even when modifying your JPA entities.
    Try it! Even the database schema will be updated on the fly.

## (Optional) Run Quarkus in JVM mode

When you're done iterating in developer mode, you can run the application as a conventional jar file.

First compile it:

```sh
./mvnw package
```

Next we need to make sure you have a PostgreSQL instance running (Quarkus automatically starts one for dev and test mode). To set up a PostgreSQL database with Docker:

```sh
docker run -it --rm=true --name quarkus_test -e POSTGRES_USER=quarkus_test -e POSTGRES_PASSWORD=quarkus_test -e POSTGRES_DB=quarkus_test -p 15432:5432 postgres:13.3
```

Connection properties for the Agroal datasource are defined in the standard Quarkus configuration file,
`src/main/resources/application.properties`.

Then run it:

```sh
java -jar ./target/quarkus-app/quarkus-run.jar
```
    Have a look at how fast it boots.
    Or measure total native memory consumption...


## See the demo in your browser

Navigate to:

<http://localhost:8080/index.html>

## Testing and coverage

```sh
./mvnw clean verify
```

Runs unit tests, integration tests (`@QuarkusIntegrationTest`, against the real packaged artifact — needs the Postgres container from the step above), and checks JaCoCo coverage (minimum 80%, report at `target/site/jacoco/index.html`).

## Health checks

SmallRye Health is enabled. With the app running:

- `GET /q/health` — overall status
- `GET /q/health/live` — liveness
- `GET /q/health/ready` — readiness (includes datasource connectivity)

## Continuous Integration

`.github/workflows/ci.yml` runs `./mvnw clean verify` (with a Postgres service container) on every push/PR to `main`.

CD is intentionally out of scope — no deployment target is defined for this assignment. The pipeline produces a verified, deployable artifact (the `/q/health/live` and `/q/health/ready` endpoints are already what a Kubernetes-style deployment would probe), and stops there.

## Troubleshooting

Using **IntelliJ**, in case the generated code is not recognized and you have compilation failures, you may need to add `target/.../jaxrs` folder as "generated sources".