# Genesis_HRM

A Java RMI desktop Human Resource Management (HRM) system, with a mock Payroll System (PRS)
that the HRM server talks to over RMI.

## Modules

| Module       | Type     | What it is                                                                                         |
|--------------|----------|----------------------------------------------------------------------------------------------------|
| `hrm-common` | library  | Remote interfaces, DTOs (Java records), enums and exceptions shared by `hrm-client` and `hrm-server`. |
| `prs-api`    | library  | Remote interface and DTOs for the mock Payroll System. Used by `hrm-server` and `prs-mock` only.      |
| `hrm-server` | runnable | RMI server: business logic, validation, JDBC DAOs (HikariCP), Flyway migrations, PostgreSQL.        |
| `prs-mock`   | runnable | Mock Payroll System RMI server, storing its data in the `prs` schema.                              |
| `hrm-client` | runnable | JavaFX desktop client (FXML + AtlantaFX theme). Talks only to `hrm-server`, never to `prs-api`.      |

```
hrm-client ──RMI/TLS──▶ hrm-server ──RMI/mutual TLS──▶ prs-mock
                            │                              │
                            └────────── PostgreSQL ────────┘
```

## Prerequisites

- JDK 25
- Maven 3.9+
- PostgreSQL (the bundled `docker-compose.yml` runs one for you; any local install also works)

## Setup

1. Database password: copy `.env.example` to `.env` and set `POSTGRES_PASSWORD`.
2. Config: copy
   - `hrm-server/src/main/resources/server.properties.example` → `server.properties`
   - `prs-mock/src/main/resources/prs.properties.example` → `prs.properties`

   and fill in the passwords. The real `.properties` files are git-ignored.
3. Certificates: follow [`certs/README.md`](certs/README.md).

## Build

```sh
mvn clean package
```

Each runnable module produces a self-contained jar with the `-all` suffix in its `target/`
folder, for example `hrm-server/target/hrm-server-1.0.0-SNAPSHOT-all.jar`.

The `hrm-client` jar bundles the JavaFX native libraries of the OS it was built on, so build it
on the platform you will run it on.

## Run

Start the components in this order:

1. PostgreSQL
   ```sh
   docker compose up -d
   ```
2. prs-mock
   ```sh
   java -jar prs-mock/target/prs-mock-1.0.0-SNAPSHOT-all.jar
   ```
3. hrm-server
   ```sh
   java -jar hrm-server/target/hrm-server-1.0.0-SNAPSHOT-all.jar
   ```
4. hrm-client
   ```sh
   java -jar hrm-client/target/hrm-client-1.0.0-SNAPSHOT-all.jar
   ```

During development you can launch the client with the JavaFX plugin instead:

```sh
mvn -pl hrm-client -am install -DskipTests
mvn -pl hrm-client javafx:run
```
