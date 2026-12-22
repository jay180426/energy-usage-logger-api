# Energy Usage Logger API

A REST API that records energy readings (kWh) for devices such as servers, laptops and routers, and reports usage per device per day and over the last N days.

Built with Java 21, Spring Boot 4, PostgreSQL 16, Flyway and Testcontainers, and runs with one `docker compose` command.

## Why it matters for sustainable computing

You cannot reduce what you do not measure. In any IT estate, a few devices usually use most of the energy. This API turns raw meter readings into two simple answers:

- **How much did each device use on a given day?**
- **Which devices used the most over the last N days?**

That is the first step towards decisions like consolidating under-used servers, scheduling heavy jobs differently, or replacing inefficient hardware.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Bean Validation) |
| Database | PostgreSQL 16 |
| Schema migrations | Flyway |
| Testing | JUnit 5, Mockito, MockMvc, Testcontainers |
| Build | Maven (via the Maven Wrapper) |
| Runtime | Docker, Docker Compose (multi-stage image, non-root user) |
| API collection | Bruno (`bruno/` folder) |

## Run it with Docker (recommended)

Requirements: Docker with Docker Compose.

```bash
git clone git@github.com:jay180426/energy-usage-logger-api.git
cd energy-usage-logger-api
cp .env.example .env        # then set your own POSTGRES_PASSWORD
docker compose up --build -d
```

The API is then available at `http://localhost:8081`. The app takes a few seconds to start after the container is up; `docker compose logs -f app` shows when it is ready.

Stop it with `docker compose down`. Add `-v` to also delete the database volume.

## Run it locally (for development)

Requirements: JDK 21 and Docker.

```bash
cp .env.example .env
docker compose up -d db      # start only PostgreSQL on port 5433
./mvnw spring-boot:run       # Spring reads .env automatically
```

## Configuration

All settings come from environment variables. Locally they are read from `.env`, which is git-ignored. `.env.example` lists every key.

| Variable | Purpose | Default |
|---|---|---|
| `POSTGRES_DB` | Database name | `energy_logger` |
| `POSTGRES_USER` | Database user | `energy_app` |
| `POSTGRES_PASSWORD` | Database password | none (must be set) |
| `DB_HOST_PORT` | Host port for PostgreSQL | `5433` |
| `APP_HOST_PORT` | Host port for the API | `8081` |
| `DB_HOST` / `DB_PORT` | Where the app finds the database | `localhost` / `5433` locally, `db` / `5432` in Compose |

## Endpoints

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| POST | `/devices` | Create a device | 201 | 400 invalid input, 409 duplicate name |
| GET | `/devices` | List devices | 200 | |
| POST | `/readings` | Record a reading | 201 | 400 invalid input, 404 unknown device |
| GET | `/readings?deviceId=1&from=YYYY-MM-DD&to=YYYY-MM-DD` | Readings for one device; `from` and `to` are optional and inclusive | 200 | 400, 404 |
| GET | `/reports/daily?date=YYYY-MM-DD` | Total kWh per device for one day, sorted by name | 200 | 400 |
| GET | `/reports/top?days=7` | Devices ranked by total kWh over the last N days (1–366, default 7) | 200 | 400 |

### Examples

```bash
# Create a device
curl -X POST http://localhost:8081/devices \
  -H 'Content-Type: application/json' \
  -d '{"name": "edge-router-01", "type": "router"}'

# Record a reading (kWh must be > 0, recordedAt must not be in the future)
curl -X POST http://localhost:8081/readings \
  -H 'Content-Type: application/json' \
  -d '{"deviceId": 1, "kwh": 0.42, "recordedAt": "2026-12-22T01:00:00Z"}'

# Readings for device 1 in December
curl 'http://localhost:8081/readings?deviceId=1&from=2026-12-01&to=2026-12-31'

# Daily report
curl 'http://localhost:8081/reports/daily?date=2026-12-22'

# Top devices over the last 7 days
curl 'http://localhost:8081/reports/top?days=7'
```

### Sample output: daily report

```json
{
  "date": "2026-12-22",
  "totalKwh": 0.420,
  "devices": [
    {
      "deviceId": 1,
      "deviceName": "edge-router-01",
      "deviceType": "router",
      "totalKwh": 0.420,
      "readingCount": 1
    }
  ]
}
```

The top report has the same `devices` shape, plus `days`, `from` and `to` showing the exact date window used.

### Error format

Errors use the standard Problem Details format (RFC 9457). Validation errors list every field problem:

```json
{
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid",
  "errors": {
    "name": "name is required",
    "type": "type is required"
  }
}
```

### Bruno collection

The `bruno/` folder contains every request above, with status assertions. Open it in [Bruno](https://www.usebruno.com/) with **Open Collection**, select the `local` environment, and run the collection.

## Running the tests

```bash
./mvnw test
```

Docker must be running: the repository tests start a throwaway PostgreSQL 16 container with Testcontainers, so the report SQL is tested against the real database, not an in-memory substitute.

| Test | Type | What it proves |
|---|---|---|
| `ReadingRepositoryReportTest` | Testcontainers | Both report queries: sums, midnight boundaries (start included, end excluded), ordering and the name tie-breaker |
| `DeviceServiceTest` | Mockito unit test | Names are trimmed; duplicates are rejected without saving |
| `DeviceControllerTest` | MockMvc | HTTP contract: 201, 400 with field errors, 409 |
| `EnergyUsageLoggerApiApplicationTests` | Testcontainers | The application starts and the entities match the Flyway schema |

The Docker image build skips tests (`-DskipTests`) because Testcontainers needs Docker, which is not available inside a Docker build. Tests run with `./mvnw test` instead.

## Design decisions

- **Flyway owns the schema.** Tables, the foreign key, the `kwh > 0` check and the index are created by `V1__create_devices_and_readings.sql`. Hibernate runs with `ddl-auto=validate`, so it only checks that the entities match and never changes the database.
- **Exact numbers.** `kwh` is `NUMERIC(12,3)` in PostgreSQL and `BigDecimal` in Java. Floating-point types would introduce rounding errors in sums.
- **Time is stored as an instant.** `recorded_at` is `TIMESTAMPTZ` and `Instant` in Java. **A "day" is a UTC day** for both filters and reports.
- **Half-open time windows.** Every range is `>= start AND < end`, so a reading at exactly midnight is counted in exactly one day.
- **"Not in the future" is validated in Java** (`@PastOrPresent`), not as a database `CHECK`, because the answer depends on when you check.
- **Duplicate names are safe under concurrency.** The service checks first for a clear error, and the database `UNIQUE` constraint catches the race when two identical requests arrive at once.
- **Secrets stay out of Git and out of the image.** `.env` is in both `.gitignore` and `.dockerignore`.
- **The container runs as a non-root user**, and the multi-stage build ships only the JRE and the jar.

### Index: measured, not guessed

The index `readings(device_id, recorded_at)` was checked with `EXPLAIN ANALYZE` on 200,000 generated readings across 52 devices:

- **Readings for one device over 7 days:** an index scan on both columns, with no sort step needed because the index is already ordered by time. About **0.3 ms**.
- **Top-devices report over 7 days:** PostgreSQL used the same index through a nested loop, once per device, instead of scanning the whole table. About **13 ms**.

A separate index on `recorded_at` was considered and **not added**: the measurement showed no need, and every extra index slows down inserts. It would become worthwhile with a very large number of devices.

## Known limitations

- No authentication. It is a learning project, not exposed to the internet.
- No pagination on list endpoints.
- Device names are case-sensitive (`Server-1` and `server-1` are different devices).
- No update or delete endpoints. Deleting a device that has readings is blocked by the foreign key.
- The app container has no health check, so "Up" in `docker compose ps` does not mean it is ready to serve requests.

## What I learned

- Writing schema changes as reviewed SQL migrations instead of letting the ORM generate them.
- Writing aggregation SQL (`JOIN`, `GROUP BY`, `SUM`, `COUNT`, `ORDER BY`) and reading `EXPLAIN ANALYZE` output. My first guess about the query plan was wrong, and measuring it taught me how PostgreSQL actually uses a composite index.
- Why time zones and midnight boundaries matter in reports, and how to test them.
- Testing against a real database with Testcontainers instead of trusting an in-memory one.
- Docker details that only show up in practice: two containers cannot share a host port, containers reach each other by service name, "Up" is not "ready", and PostgreSQL only applies its password the first time a volume is created.
