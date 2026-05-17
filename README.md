[![Build](https://github.com/Gushchin-A/user-storage-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Gushchin-A/user-storage-api/actions/workflows/ci.yml)

## User Storage API

Educational backend project for learning Spring Boot, REST API, testing, Docker and integration patterns.

The project includes CRUD operations for users, external API interaction, Outbox Pattern with ShedLock, integration testing and CI setup.

#### Stack
- Java 21
- Spring Boot 3
- Hibernate / Spring Data JPA
- PostgreSQL
- Flyway
- Docker & Docker Compose
- JUnit 5
- Mockito
- WireMock
- Testcontainers
- Spotless
- Checkstyle
- PMD
- GitHub Actions CI

#### Features
- REST API for user management
- CRUD operations
- Soft delete
- Integration with external API
- Outbox Pattern implementation
- Scheduler locking with ShedLock
- Integration and unit tests
- Dockerized local environment
- Static code analysis and formatting

---

### Project launch
```bash
docker compose up -d
./gradlew build
./gradlew bootRun
```