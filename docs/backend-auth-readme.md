# Auth System Repository

Full-stack JWT authentication project organized as a GitHub-friendly monorepo with separate backend and frontend source folders.

## Repository Layout

```text
.
+-- .gitignore
+-- README.md
+-- database/
¦   +-- schema.sql
+-- source/
    +-- backend/
    ¦   +-- pom.xml
    ¦   +-- src/
    ¦       +-- main/
    ¦           +-- java/com/example/auth/
    ¦           ¦   +-- AuthApplication.java
    ¦           ¦   +-- config/
    ¦           ¦   +-- controller/
    ¦           ¦   +-- dto/
    ¦           ¦   +-- exception/
    ¦           ¦   +-- model/
    ¦           ¦   +-- repository/
    ¦           ¦   +-- security/
    ¦           ¦   +-- service/
    ¦           +-- resources/
    ¦               +-- application.properties
    +-- frontend/
        +-- app.js
        +-- dashboard.html
        +-- login.html
        +-- register.html
        +-- styles.css
```

## What Changed

- The Spring Boot API now lives under `source/backend`
- The vanilla HTML/CSS/JavaScript client now lives under `source/frontend`
- Database setup files live under `database`
- Backend CORS is enabled for local frontend development on separate ports

## Backend Stack

- Java 17+
- Spring Boot
- Spring Security
- JWT
- BCrypt
- Spring Data JPA / Hibernate
- MySQL

## Frontend Stack

- HTML
- CSS
- Vanilla JavaScript

## MySQL Setup

Create the database:

```sql
CREATE DATABASE IF NOT EXISTS auth_db;
```

The manual schema is available at `database/schema.sql`.

Hibernate is also configured to auto-create/update tables from the JPA entities.

## Environment Variables

Before starting the backend, set:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="change-this-secret-to-at-least-32-characters"
```

Optional:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/auth_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
$env:JWT_EXPIRATION_MS="86400000"
```

## Run The Backend

```powershell
cd "source/backend"
mvn spring-boot:run
```

The API runs at:

```text
http://localhost:8080
```

## Run The Frontend

Serve the `source/frontend` folder with any simple static server.

One easy option from the repo root:

```powershell
cd "source/frontend"
python -m http.server 5500
```

Then open:

- [Register](http://localhost:5500/register.html)
- [Login](http://localhost:5500/login.html)
- [Dashboard](http://localhost:5500/dashboard.html)

The frontend is already configured to call the backend API at `http://localhost:8080`.

## API Endpoints

### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "Ada Lovelace",
  "email": "ada@example.com",
  "password": "secret123"
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "ada@example.com",
  "password": "secret123"
}
```

### Protected Dashboard

```http
GET /api/dashboard
Authorization: Bearer <jwt-token>
```

## Notes

- JWT is stored in browser `localStorage`
- Logout is client-side token removal
- This layout is ready for GitHub as a small monorepo-style repository
