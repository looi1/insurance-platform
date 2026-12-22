# Architecture decisions

## Overview

`claims-api` is a modular monolith organised by feature. It handles every user
action over REST. A small `claims-worker` (added with the Kafka feature) consumes
events and does follow-up work: notifications and staff dashboard figures.

## Decisions

| Decision | Reason | Trade-off |
|---|---|---|
| Spring Boot | Existing experience, so the code can be defended | None significant |
| Modular monolith | One team, strong transactions, clear places to split later | Features are deployed together |
| Separate worker | Slow follow-up work never blocks a claim | One more process to run |
| REST for commands and queries | The user needs an immediate, definite answer | - |
| Kafka for side effects | Notifications and staff totals can happen moments later | Staff totals can be seconds behind |
| Transactional outbox | No event is lost between PostgreSQL and Kafka | Events can arrive twice, so the consumer must skip repeats |
| Only `claim` changes claim status | Lifecycle rules stay in one place | Other features must go through `ClaimService` |
| Claimant dashboard reads live tables | A new claim must appear immediately | - |
| One database, two schemas | Simple to run; ownership is still visible | API and worker share a database |
| Spring Security resource server for JWT | Less custom security code; easier move to single sign-on | - |
| Polling for screen updates | Simple and fast enough at this scale | Updates are not instant |

## Assumptions

- A team is a market.
- Managers can view all claims but do not decide them.
- Claimants can edit a claim only before an officer picks it up.

## Left out

- Policy lookup: `policyNumber` is text and the officer confirms coverage.
- Withdraw, reassign, and marking notifications as read.
- Real payments, real email, fraud checks and single sign-on.
