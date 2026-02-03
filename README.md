# Listing Service

## Tech stack

- Java 17+ (project targets modern JDK)
- Spring Boot (Web, Data JPA, Security resource-server, Validation)
- PostgreSQL (database)
- Hibernate / JPA
- Spring Data JPA Specifications for filtering
- OpenAPI / springdoc for API documentation
- Maven wrapper (`mvnw`, `mvnw.cmd`) for build and run
- Docker Compose for local PostgreSQL

## Project structure (important folders)

- `src/main/java` — application source
- `src/main/resources/application.yaml` — runtime configuration
- `src/test` — tests
- `docker-compose.yaml` — compose file to start PostgreSQL for local development
- `.env` — environment variables used by `docker-compose` and by `application.yaml`

## Prerequisites

- Java 17+ installed and JAVA_HOME set
- Maven (optional, project includes Maven wrapper)
- Docker & Docker Compose (to run the DB locally)

## Environment variables

The project reads several variables from environment (or from `.env` when using `docker-compose`):

- `POSTGRES_DB` — database name (example: `listing`)
- `POSTGRES_USER` — DB user (example: `root`)
- `POSTGRES_PASSWORD` — DB password
- `POSTGRES_PORT` — host port to expose Postgres (example: `5432`)
- `POSTGRES_HOST` — hostname used by application to connect to DB
- `JWT_ISSUER_URI` — issuer URI for JWT validation
- `JWT_JWK_SET_URI` — JWK set URI for JWT key discovery

A sample `.env` is included in the repository. When using Docker Compose, the compose file already reads values from `.env`.

## Run with Docker Compose (Postgres)

This project expects a PostgreSQL instance. The easiest way for local development is Docker Compose.

Open PowerShell in the project root and run:

```powershell
# start postgres in background
docker-compose up -d

# view logs
docker-compose logs -f postgres
```

The compose file uses the `.env` file in repository root for DB creds and port mapping.

## Run application locally (using Maven wrapper)

From PowerShell in the project root you can:

```powershell
# run the app using the Maven wrapper (Windows)
./mvnw.cmd spring-boot:run

# or build and run artifact
./mvnw.cmd clean package -DskipTests
java -jar target/*.jar
```

The Spring Boot app listens on port `9090` by default (see `src/main/resources/application.yaml`).

If you use a different DB host/port, export the variables or update `application.yaml` accordingly.

## Run tests

Run unit tests with the wrapper:

```powershell
./mvnw.cmd test
```

## API and OpenAPI (Swagger UI)

The project includes OpenAPI configuration. When the application runs, the OpenAPI UI is typically available at:

http://localhost:9090/swagger-ui.html

(If your project config exposes a different path check `OpenApiConfig` under `config`.)

## Notes about security and JWT

This service is configured as a resource server that validates JWT tokens. You must provide `JWT_ISSUER_URI` and `JWT_JWK_SET_URI` (the included `.env` contains example local values). Some endpoints require `HOST` role and expect a JWT claim `userId` to be present (used to identify the host owner of listings).
