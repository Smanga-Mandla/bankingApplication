# Digital Banking API

A Java REST API for digital banking, built with Spring Boot, Spring Data JPA, and PostgreSQL. The project is under active development.

## Current modules

- **Customers:** CRUD REST endpoints at `/api/v1/customers`, with request/response DTOs, validation, and centralized exception handling.
- **Accounts:** Entity, DTOs, enums, and repository are present. Account service and REST endpoints are not implemented yet.

## Requirements

- Java 21
- PostgreSQL 17

The local datasource settings in `src/main/resources/application.properties` use `localhost:5432`, database `banking_db`, and user `postgres`. Supply the database password through the `DB_PASSWORD` environment variable; never commit credentials.

Create and configure the database separately before starting the API. The provided run command disables Hibernate schema updates so starting the application will not create or alter tables:

```powershell
if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
    throw "DB_PASSWORD is not set in this PowerShell session."
}

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.jpa.hibernate.ddl-auto=none"
```

The application listens on port `8080`. Customer routes:

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/v1/customers` | Create a customer |
| `GET` | `/api/v1/customers` | List customers |
| `GET` | `/api/v1/customers/{id}` | Get a customer |
| `PUT` | `/api/v1/customers/{id}` | Update a customer |
| `DELETE` | `/api/v1/customers/{id}` | Delete a customer |

## Build and tests

```powershell
.\mvnw.cmd clean test
```

The current tests cover service logic and the MVC layer; they do not verify persistence against a live PostgreSQL database.

## License

No license has been selected yet.
