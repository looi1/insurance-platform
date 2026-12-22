# Claims Platform

Motor and property claims platform for claimants and claims staff.

- **Backend:** Spring Boot modular monolith (`backend/claims-api`)
- **Database:** PostgreSQL
- **Messaging:** Apache Kafka
- **Frontend:** Angular (`frontend`)

See the [AI working journal](docs/AI_JOURNAL.md) for the design decisions and the reasons behind them.

## Prerequisites

- JDK 21 or later, with `JAVA_HOME` pointing to it
- Node.js 24.15+ or 26+
- Docker Desktop, running

Maven is not needed: the project includes the Maven wrapper.

## Run locally (PowerShell)

```powershell
# 1. PostgreSQL and Kafka, from the repository root
docker compose up -d --wait

# 2. API, in a new terminal
cd backend
$env:JAVA_HOME = "C:\path\to\jdk-21"   # only if JAVA_HOME is an older version
.\mvnw.cmd -pl claims-api spring-boot:run "-Dspring-boot.run.profiles=local"

# 3. Frontend, in a new terminal
cd frontend
npm install
npm start
```

| Service | Address |
|---|---|
| Frontend | http://localhost:4200 |
| API health | http://localhost:8081/actuator/health |
| API docs | http://localhost:8081/swagger-ui.html |
| PostgreSQL | localhost:15432 (database, user and password: `claims`) |
| Kafka | localhost:9092 |

## Demo accounts

Loaded automatically with the `local` profile. Every password is `Password123!`.

| Email | Role | Team |
|---|---|---|
| claimant1@example.com | Claimant | |
| claimant2@example.com | Claimant | |
| officer.sg@example.com | Officer | Team SG |
| officer.my@example.com | Officer | Team MY |
| manager@example.com | Manager | |

To log in from PowerShell:

```powershell
$body = @{ email = "officer.sg@example.com"; password = "Password123!" } | ConvertTo-Json
Invoke-RestMethod http://localhost:8081/api/auth/login -Method Post -ContentType "application/json" -Body $body
```

## Test

```powershell
cd backend;  .\mvnw.cmd test
cd frontend; npm test
```

Stop the containers with `docker compose down`. Add `-v` to delete the data too.
