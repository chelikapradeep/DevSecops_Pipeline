Docker Compose guide
====================

This project provides multi-container Docker support for the healthcare application. The compose file builds and runs three service containers (patient, appointment, report) plus a MySQL database.

Files added:
- `docker/patient/Dockerfile`
- `docker/appointment/Dockerfile`
- `docker/report/Dockerfile`
- `docker-compose.yml`

Quick start
-----------

1. Build and start all containers:

```bash
docker-compose up --build
```

2. Stop and remove containers:

```bash
docker-compose down
```

Ports exposed on the host:
- patient-service: 8080
- appointment-service: 8081
- report-service: 8082
- MySQL: 3306

Environment & MySQL
-------------------

- MySQL credentials (as configured in `docker-compose.yml`):
  - user: `healthuser`
  - password: `healthpass`
  - database: `healthcare`
  - root password: `rootpass`

- Each service sets `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` to connect to the `mysql` service (internal Docker DNS).
- Demo data and report storage mode are enabled via `SPRING_APPLICATION_JSON` in `docker-compose.yml`.

Testing & verification
----------------------

1. Verify containers are running:

```bash
docker ps
```

2. Check compose service status:

```bash
docker-compose ps
```

3. View service logs:

```bash
docker logs patient-service
docker logs appointment-service
docker logs report-service
docker logs healthcare-mysql
```

4. Troubleshooting checks:

```bash
docker-compose ps
docker network ls
docker logs <container-name>
```

Common issues & fixes
- ---------------------

- MySQL not ready: Compose uses `depends_on` with health conditions; if services start before MySQL is ready you may see datasource connection errors. Retry `docker-compose restart` after MySQL initializes, or inspect `health` using `docker ps` / `docker-compose ps`.
- Port conflicts: ensure host ports 8080/8081/8082/3306 are free, or change the host mapping in `docker-compose.yml`.
- Missing environment/property binding: `SPRING_APPLICATION_JSON` is used to set nested properties. You can override any property using environment variables or compose `environment` entries.
- Database migrations: The application currently uses JPA `ddl-auto` settings from `application.yml`. For production, use proper migration tooling and a persistent volume for MySQL.

Advanced: one-off container run
-----------------------------

Build the image for patient-service only:

```bash
docker build -f docker/patient/Dockerfile -t healthcare-patient:latest .
```

Run patient-service connecting to local MySQL (example):

```bash
docker run --rm -p 8080:8080 \
  --name healthcare-patient \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/healthcare?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" \
  -e SPRING_DATASOURCE_USERNAME=healthuser \
  -e SPRING_DATASOURCE_PASSWORD=healthpass \
  healthcare-patient:latest
```

Notes
-----
- The compose setup builds the application inside the Docker builder stage using Maven. For faster iterative development consider building the jar locally and using a simpler runtime image that copies the pre-built jar.
- The Dockerfiles use `-DskipTests` during image build; adjust as needed.

If you want, I can:
- Add small wait-for scripts to ensure services only start after MySQL is accepting connections.
- Add a local `.env` file and reference it from `docker-compose.yml` for credentials.