# Java Education Platform

Educational platform with video courses, quizzes, interactive assignments, built-in IDE, and IntelliJ IDEA plugin.

## Architecture

```
java-edu-platform/
├── backend/          # Spring Boot 3.2 + Java 21 API
├── frontend/         # React 19 + Vite + Monaco Editor
├── intellij-plugin/  # IntelliJ Platform Plugin (Kotlin/Java)
└── executor/         # Docker image for sandboxed code execution
```

## Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+
- Docker & Docker Compose (for PostgreSQL and sandboxed code execution)
- IntelliJ IDEA (for plugin development)

## Quick Start

### 1. Build Executor Image

```bash
cd executor
./build.sh
```

### 2. Start PostgreSQL

```bash
docker-compose up -d postgres
```

### 3. Initialize Database

```bash
# Connect to PostgreSQL and run schema
psql -h localhost -U edu_user -d edu_platform -f backend/src/main/resources/schema.sql
```

### 4. Run Backend

```bash
cd backend
mvn spring-boot:run
```

API available at: `http://localhost:8080/api`

### 5. Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend available at: `http://localhost:3000`

### 6. Build IntelliJ Plugin

```bash
cd intellij-plugin
mvn package
```

Install the generated `.jar` from `target/` into IntelliJ IDEA via **Settings → Plugins → Install from Disk**.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | Login |
| GET | `/courses` | List published courses |
| GET | `/courses/{id}` | Course detail |
| GET | `/assignments/course/{courseId}` | List assignments |
| POST | `/execute/java` | Execute Java code |
| POST | `/submissions` | Submit solution |

## Features

- **Video Courses** - structured lessons with progress tracking
- **Quizzes** - multiple choice and code-fill questions
- **Interactive Assignments** - hands-on coding tasks
- **Built-in IDE** - Monaco Editor with Java compilation via backend
- **IntelliJ Plugin** - load assignments and submit from your IDE

## Security

- JWT-based authentication
- BCrypt password hashing
- Role-based access control (STUDENT, INSTRUCTOR, ADMIN)
- **Sandboxed code execution** via Docker containers with:
  - Network isolation (`--network none`)
  - Memory limits (`--memory 256m`)
  - CPU limits (`--cpus 1.0`)
  - Read-only filesystem (`--read-only`)
  - Non-root user execution
  - Execution timeout (10s default)
- Fallback to process-based execution in development (Docker unavailable)

**Important:** For production deployments, Docker sandbox is mandatory. Process-based execution does not protect against malicious code.

## Configuration

Key settings in `backend/src/main/resources/application.yml`:

| Property | Default | Description |
|----------|---------|-------------|
| `jwt.secret` | (required) | JWT signing secret |
| `execution.timeout-ms` | 10000 | Code execution timeout |
| `execution.max-memory-mb` | 256 | JVM max heap for student code |
| `execution.docker-image` | `java-executor:21` | Docker image for sandboxed execution |
