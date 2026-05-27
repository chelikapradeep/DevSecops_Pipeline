# Healthcare Platform

Spring Boot 3.x / Java 17 healthcare API. This iteration implements the common project structure and Patient Service with JWT authentication, BCrypt password hashing, validation, Swagger, Lombok, MySQL, and global exception handling.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Maven
- Spring Web, Spring Security, Spring Data JPA, Validation
- MySQL
- JWT
- Lombok
- Swagger / OpenAPI

## Folder Structure

```text
src/main/java/com/healthcare
|-- HealthcarePlatformApplication.java
|-- common
|   |-- ApiExceptionHandler.java
|   |-- StartupHealthCheck.java
|   |-- enums/Role.java
|   `-- exception/*.java
|-- config
|   `-- OpenApiConfig.java
|-- patient
|   |-- controller/PatientController.java
|   |-- dto/*.java
|   |-- entity/AppUser.java
|   |-- repository/UserRepository.java
|   |-- service/PatientService.java
|   `-- service/impl/PatientServiceImpl.java
`-- security
    |-- JwtAuthenticationFilter.java
    |-- JwtUtil.java
    `-- SecurityConfig.java
```

Appointment and report packages are still present from the existing project, but this pass focuses on common structure and Patient Service.

## MySQL Setup

Create a MySQL database:

```sql
CREATE DATABASE healthcare_db;
```

Default connection settings are configured with environment-variable overrides:

```yaml
DB_URL=jdbc:mysql://localhost:3306/healthcare_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=
JWT_SECRET=healthcare-demo-secret-key-healthcare-demo-secret-key
```

## Run Instructions

```powershell
mvn clean test
mvn spring-boot:run
```

The API runs at:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Patient Service APIs

### Register

```http
POST /register
Content-Type: application/json

{
  "fullName": "Priya Sharma",
  "email": "patient@example.com",
  "password": "password123",
  "role": "PATIENT"
}
```

Allowed roles:

```text
PATIENT
DOCTOR
ADMIN
```

### Login

```http
POST /login
Content-Type: application/json

{
  "email": "patient@example.com",
  "password": "password123"
}
```

### Profile

```http
GET /profile/{id}
Authorization: Bearer <jwt-token>
```

Admins can view any profile. Patients and doctors can view only their own profile.

## Postman Examples

Register:

```http
POST http://localhost:8080/register
Content-Type: application/json

{
  "fullName": "Priya Sharma",
  "email": "patient@example.com",
  "password": "password123",
  "role": "PATIENT"
}
```

Login:

```http
POST http://localhost:8080/login
Content-Type: application/json

{
  "email": "patient@example.com",
  "password": "password123"
}
```

Copy the `token` value from the login response.

Profile:

```http
GET http://localhost:8080/profile/1
Authorization: Bearer <jwt-token>

## Docker (Local end-to-end)

Start all services with MySQL:

```bash
docker-compose up --build
```

Services exposed on host:
- patient-service: `http://localhost:8080`
- appointment-service: `http://localhost:8081`
- report-service: `http://localhost:8082`

If services fail to start, inspect logs:

```bash
docker-compose ps
docker logs healthcare-mysql
docker logs patient-service
```

## End-to-end testing flow

1. Register patient (or use demo user `patient@example.com` / `password123`)
2. Login to obtain JWT
3. Call `GET /doctors` to list doctors
4. Call `POST /appointments` to book an appointment (requires JWT)
5. Attempt to book same timeslot to verify double-book prevention
6. Upload report using `POST /upload-report` (multipart/form-data)
7. Retrieve signed URL via `GET /reports/download/{id}` and verify access

## Local E2E scripts

Two small scripts are included to exercise upload/download flows against a running `report-service` instance on `http://localhost:8082`:

- `scripts/e2e-test.sh` — a bash script using `curl` and `jq`.
- `scripts/e2e-test.ps1` — a PowerShell script for Windows PowerShell.

Usage (after services are running):

```bash
# bash
bash scripts/e2e-test.sh ./sample-report.pdf

# PowerShell
pwsh scripts/e2e-test.ps1 -FilePath .\sample-report.pdf
```

Note: This environment does not include Docker/Docker Compose. Run `docker-compose up --build` on your machine to bring up MySQL and MinIO for local S3 testing.

## Production recommendations

- Use Flyway or Liquibase for DB migrations instead of `ddl-auto`.
- Externalize secrets (JWT secret, DB password, AWS credentials) via a secrets manager.
- Use managed RDS for MySQL and S3 for report storage. Enable encryption and lifecycle rules in S3.
- Add healthchecks and monitoring (Prometheus/Grafana) and centralized logs.
- Build optimized Docker images with CI/CD and push to a registry.

## Remaining suggestions

- Expand Postman collection with test scripts for authentication flow.
- Add integration tests that start services with Testcontainers for DB/S3 emulation.

## Local E2E scripts

Two small scripts are included to exercise upload/download flows against a running `report-service` instance on `http://localhost:8082`:

- `scripts/e2e-test.sh` — a bash script using `curl` and `jq`.
- `scripts/e2e-test.ps1` — a PowerShell script for Windows PowerShell.

Usage (after services are running):

```bash
# bash
bash scripts/e2e-test.sh ./sample-report.pdf

# PowerShell
pwsh scripts/e2e-test.ps1 -FilePath .\sample-report.pdf
```

Note: This environment does not include Docker/Docker Compose. Run `docker-compose up --build` on your machine to bring up MySQL and MinIO for local S3 testing.

```
