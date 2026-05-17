# Backend

Spring Boot JWT authentication API for the Memory Game project.

## Main Files

- `pom.xml` contains the Maven project configuration.
- `src/main/java/com/example/auth` contains controllers, services, security, DTOs, models, repositories, and app startup code.
- `src/main/resources/application.properties` contains backend configuration.

## Expected Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/dashboard`

## Run

```powershell
mvn spring-boot:run
```
