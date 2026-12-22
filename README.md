# Claims Platform

A platform for motor and property insurance claims, used by claimants and claims staff.

| Who | What they can do |
|---|---|
| **Claimant** | Submit a claim, follow its status, answer questions, accept or decline the approved amount, get notified of updates |
| **Officer** | Pick up claims, assess them, ask questions, approve or reject, settle, see task counts and their team's figures |
| **Manager** | View any claim, approve amounts above 100,000 USD or send them back, see every team's figures |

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

## Run locally

These commands are for PowerShell. On macOS or Linux, use `sh ./mvnw` and `npm` instead of
`.\mvnw.cmd` and `npm.cmd`.

```powershell
# 1. PostgreSQL and Kafka, from the repository root
docker compose up -d --wait

# 2. API, in a new terminal
cd backend
$env:JAVA_HOME = "C:\path\to\jdk-21"   # only if JAVA_HOME is an older version
.\mvnw.cmd -pl claims-api spring-boot:run "-Dspring-boot.run.profiles=local"

# 3. Frontend, in a new terminal
cd frontend
npm.cmd install
npm.cmd start
```

Then open http://localhost:4200 and log in with a demo account.

| Service | Address |
|---|---|
| Frontend | http://localhost:4200 |
| API health | http://localhost:8081/actuator/health |
| API docs | http://localhost:8081/swagger-ui.html |
| PostgreSQL | localhost:15432 (database, user and password: `claims`) |
| Kafka | localhost:9092 |

## Demo accounts

For local use only. They are created with the `local` profile, and every password is `Password123!`.

| Email | Role | Team |
|---|---|---|
| claimant1@example.com | Claimant | |
| claimant2@example.com | Claimant | |
| officer.sg@example.com | Officer | Team SG |
| officer.my@example.com | Officer | Team MY |
| manager@example.com | Manager | |

## How a claim moves

```
SUBMITTED → UNDER_REVIEW → APPROVED → ACCEPTED → SETTLED
```

- The officer can ask a question, which pauses the claim (`INFO_REQUESTED`) until the claimant answers.
- An approved amount above 100,000 USD waits for a manager (`PENDING_APPROVAL`).
- The claimant accepts the approved amount, or declines it, which returns the claim to `UNDER_REVIEW`.
- An officer can return a claim to the queue, or reject it (`REJECTED`), which is final.

## REST and Kafka

- **REST** is used for every action and query, because the person needs the result straight away.
- **Kafka** is used for what can happen afterwards. Each saved claim change is published to the
  `claims.events` topic, and a consumer turns it into a notification for the claimant.

## Test

```powershell
cd backend;  .\mvnw.cmd test
cd frontend; npm.cmd test -- --watch=false
```

## Left out, and known limits

Left out because of the time limit:

- **Outbox table:** if Kafka is down, the claim is saved but its notification is lost.
- **Separate worker:** the Kafka consumer runs inside the API.
- **File uploads:** claimants answer questions in text only.

Known limits:

- Editing a claim and revealing the policy number work in the API but have no screen.
- A claim stays paused if the claimant never answers a question.
- Staff pages do not refresh by themselves.

With more time, in this order:

1. Add the outbox table.
2. Limit wrong attempts at login and when checking the vehicle registration or postcode.
3. Test against a real database and Kafka, including two people acting on a claim at once.
4. Keep the token in an `HttpOnly` cookie, so scripts on the page cannot read it.

Stop the containers with `docker compose down`. Add `-v` to delete the data too.
