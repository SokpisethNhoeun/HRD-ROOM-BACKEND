# EduTrace — API

> Spring Boot REST API for a comprehensive educational management system, featuring classroom coordination, assessment tracking, real-time chat, meeting room booking, and AI-powered teacher assistance.

## Tech Stack

- **Java** 21
- **Spring Boot** 4.x
- **MyBatis** — SQL mapping & data access
- **Spring Security** — OAuth2 & Keycloak integration
- **PostgreSQL** — relational database
- **Redis** — OTP/reset token and active work-session state
- **Maven** — build tool
- **Swagger / OpenAPI** — API documentation
- **Spring AI** — Gemini AI integration

## Prerequisites

- [Java 21+](https://adoptium.net/)
- [Maven 3.8+](https://maven.apache.org/)
- [PostgreSQL 16+](https://www.postgresql.org/)
- [Redis](https://redis.io/)
- [Keycloak](https://www.keycloak.org/) (for authentication)
- (Optional) [Docker](https://www.docker.com/) for containerized setup

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/14th-Gen-Basic-Course-Final-Project/HRD-Room-API.git
cd EduTrace-API
```

### 2. Configure environment variables

Copy the example env file and fill in your values:

```bash
cp .env-example .env
```

`.env` is referenced in `src/main/resources/application.yaml`. Below are the key variables required:

```properties
# KEYCLOAK
KEYCLOAK_REALM=
KEYCLOAK_CLIENT_ID=
KEYCLOAK_CLIENT_SECRET=
KEYCLOAK_AUTH_SERVER_URL=

# EXTERNAL API SERVICE
API_BASE_URL=

# POSTGRES
POSTGRES_DB=
POSTGRES_USER=
POSTGRES_PASSWORD=
POSTGRES_PORT=

# DATABASE CONFIG
DB_URL=
DB_USERNAME=
DB_PASSWORD=

# REDIS CONFIG
REDIS_HOST=
REDIS_PORT=
REDIS_PASSWORD=

# MAIL CONFIG
MAIL_HOST=
MAIL_PORT=
MAIL_USERNAME=
MAIL_PASSWORD=

# S3 CONFIG
S3_URL=
S3_ACCESS_KEY=
S3_SECRET_KEY=
S3_BUCKET_NAME=

# KNOCK CONFIG
KNOCK_API_KEY=
KNOCK_BASE_URL=

# OPEN AI
GEMINI_API_KEY=

# JWT
JWT_SECRET=
```

### 3. Set up the database

```bash
# Create the database
psql -U postgres -c "CREATE DATABASE hrd_room_db;"

# Apply schema
psql -U postgres -d hrd_room_db -f src/main/resources/schema.sql
```

### 4. Seed demo data (Optional)

To quickly populate the database with product-like sample data for Android UI testing:

```bash
psql -U postgres -d hrd_room_db -f src/main/resources/mockdata.sql
```

This will create:
- **Teacher:** `teacher@gmail.com`
- **Student:** `student@gmail.com`
- **Subjects:** Java, Spring Boot, Databases, Android, Web Frontend, Testing, DevOps, and Capstone.
- **Large sample set:** 36 students, 18 assessments, assignments, submissions, grades, work sessions, meetings, chat, notifications, calendar events, and reports.

### 5. Build and run

```bash
./mvnw clean install
./mvnw spring-boot:run
```

The API will start at `http://localhost:8080`.

## Running with Docker (Optional)

```bash
docker compose up -d --build
```

## API Documentation

Once running, Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```
