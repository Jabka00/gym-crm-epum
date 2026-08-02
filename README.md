# Gym CRM

Spring Boot + Hibernate CRM for trainees, trainers, and training sessions.

## Requirements

- Java 21
- Maven 3.9+
- Docker

## Setup

```bash
cp .env.properties.example .env.properties
```

## Run

```bash
docker compose up -d
mvn spring-boot:run
```

Default profile is `local` (Docker MySQL on port `3307`).

Activate another profile:

```bash
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run

# or
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# or
java -jar target/gym-crm-1.0.0-SNAPSHOT.jar -Dspring.profiles.active=stg
```

Stop database:

```bash
docker compose down
```

## Profiles

| Profile | Config | DB credentials | `ddl-auto` |
|---------|--------|----------------|------------|
| `local` (default) | `application-local.yml` | `.env.properties` / env vars | `validate` |
| `dev` | `application-dev.yml` | env vars (required) | `update` |
| `stg` | `application-stg.yml` | env vars (required) | `validate` |
| `prod` | `application-prod.yml` | env vars (required) | `validate` |
| `test` | `application-test.yml` | defaults for Docker MySQL | `validate` |

Shared settings live in `application.yml`. Sensitive values use placeholders:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `DB_DRIVER` (optional, defaults to MySQL)

`.env.properties` is loaded automatically when present (`spring.config.import`) and is gitignored. Commit only `.env.properties.example`.

## Tests

```bash
mvn test
```

Tests use the `test` profile with an in-memory H2 database (`application-test.yml`). Docker MySQL is **not** required for `mvn test`.

| Layer | Approach |
|-------|----------|
| Service | Mockito unit tests |
| Repository | `@DataJpaTest` + H2 (`@RepositoryDataJpaTest`) |
| Controller | `@WebMvcTest` + MockMvc (services mocked) |
| Auth flow | sparse `@SpringBootTest` + H2 |

Docker MySQL is still used for local app runs (`mvn spring-boot:run`).

## Database

MySQL runs in Docker on host port `3307` (container `3306`). Schema and seed data are applied on first container start from `docker/mysql/init/`.

| | |
|---|---|
| Database | `gymdb` |
| User | `gym_user` |
| Password | see `.env.properties` / `.env.properties.example` |

## Structure

- `entity` — JPA entities
- `repository` — Hibernate `SessionFactory` repositories
- `service` — business logic
- `mapper` — DTO mapping
- `config` — Spring Boot / Hibernate configuration
