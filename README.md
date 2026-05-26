# Healthcare Platform

Spring Boot REST API for a healthcare startup scenario with user authentication, appointment booking, report upload/download, and booking notifications.

## Run

```powershell
mvn spring-boot:run
```

The API runs at `http://localhost:8081`.

The default database is in-memory H2:

- Console: `http://localhost:8081/h2-console`
- JDBC URL: `jdbc:h2:mem:healthcare`
- User: `sa`
- Password: empty

## Configuration

Local report storage is enabled by default. To use S3, set:

```powershell
$env:REPORT_STORAGE_MODE="s3"
$env:REPORT_S3_BUCKET="your-bucket-name"
$env:AWS_REGION="ap-south-1"
```

AWS credentials are read by the AWS SDK default provider chain.

## Main APIs

## Demo data

On startup, the app creates these demo users in the in-memory H2 database:

| Role | Email | Password |
| --- | --- | --- |
| PATIENT | `patient@example.com` | `password123` |
| DOCTOR | `doctor@example.com` | `password123` |
| ADMIN | `admin@example.com` | `password123` |

It also creates one sample appointment for the patient and doctor.

### User Service

Register:

```http
POST /register
Content-Type: application/json

{
  "fullName": "Dr Smith",
  "email": "doctor@example.com",
  "password": "password123",
  "role": "DOCTOR"
}
```

Login:

```http
POST /login
Content-Type: application/json

{
  "email": "doctor@example.com",
  "password": "password123"
}
```

Profile:

```http
GET /users/profile
Authorization: Bearer <token>
```

### Appointment Service

Book:

```http
POST /appointments/book
Authorization: Bearer <patient-token>
Content-Type: application/json

{
  "doctorId": 1,
  "appointmentTime": "2026-06-01T10:30:00",
  "reason": "General consultation"
}
```

History:

```http
GET /appointments/history
Authorization: Bearer <token>
```

Cancel:

```http
POST /appointments/cancel
Authorization: Bearer <token>
Content-Type: application/json

{
  "appointmentId": 1
}
```

### Report Service

Upload:

```http
POST /reports/upload?doctorId=1
Authorization: Bearer <patient-token>
Content-Type: multipart/form-data

file=<medical-report-file>
```

List:

```http
GET /reports/list
Authorization: Bearer <token>
```

Download metadata:

```http
GET /reports/download/1
Authorization: Bearer <token>
```

With local storage, the response includes `/reports/content/{id}`. With S3 storage, the response includes a signed S3 URL.
