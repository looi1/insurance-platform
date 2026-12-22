# Architecture decisions

## How it fits together

```
Angular  ──REST──►  claims-api  ──►  PostgreSQL
                         │                ▲
                         └──► Kafka ──► claims-worker
```

- **claims-api** handles everything a user does and replies immediately.
- **claims-worker** does follow-up work, such as notifications and staff dashboard figures.

`claims-worker` is planned and will be added with the Kafka feature.

## Structure

- **Modular monolith, not microservices.** There is one team, and claims need reliable
  transactions. Each feature has its own package, so it can be split out later.
- **A separate worker.** Slow follow-up work never holds up a claim.
- **Only the `claim` feature changes a claim's status.** The rules stay in one place.

## Communication

- **REST for user actions.** The user needs a clear answer straight away.
- **Kafka for follow-up work.** It can happen a few seconds later.
- **Outbox table.** Events are saved with the claim, so none are lost if Kafka is down.
- **Polling for screen updates.** Simple, and fast enough for now.

## Data

- **PostgreSQL with two schemas.** `claims` belongs to the API and `reporting` to the worker.
- **Claimants see live data.** A new claim must appear immediately. Staff totals can be
  a few seconds behind.
- **The database checks important rules too.** Bad data is rejected even if the code has a bug.

## Login and security

- **JWT, with no server sessions.** The frontend sends the token with every request.
- **The token holds only the user ID and role, and lasts one hour.** Anyone holding a token
  can read it. The downside is that a role change takes effect only at the next login.
- **Login returns `staff`, not the role.** Role logic stays in the backend.
- **Wrong password and unknown email give the same error.** Nobody can find out which
  emails are registered.

## Assumptions

- A team is a market.
- Managers can view all claims but do not decide them.
- Claimants can edit a claim only before an officer picks it up.
- Accounts already exist, so there is no registration page.

## Left out for now

- Policy lookup
- Withdrawing or reassigning a claim, and marking notifications as read
- Real payments, real email, fraud checks and single sign-on

## With more time

- Keep the token in an `HttpOnly` cookie, so scripts on the page cannot read it.
- Push updates to the screen instead of polling.
