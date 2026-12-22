# AI working journal

> Entries marked DRAFT were written by the AI from the design conversation.
> Rewrite them in your own words before submitting.

## Design (DRAFT)

| Topic | AI suggested | Outcome | Reasoning |
|---|---|---|---|
| Backend | .NET 10 | Overrode: Spring Boot | I have Spring Boot experience |
| Service boundaries | Modular monolith plus worker | Accepted | Time constraint |
| Authorization | - | I raised the need to separate claimants and staff; AI proposed a module, not a service | _add yours_ |
| Package layout | By feature | Accepted, and asked for simpler file names | _add yours_ |
| Policy lookup | Separate `policy` module | Overrode: skipped, replaced by assessment | The scope is staff assessing legitimacy |
| Staff features | Staff actions inside `claim` | Overrode: split into `assignment` and `assessment` | They are different features |
| File upload | Leave out | Overrode: added `document` | Claimants need to send photos and files |
| Claimant changes status | - | I asked for it; AI challenged it, so claimants perform actions and the backend sets the status | _add yours_ |
| Claimant dashboard | Staff dashboard only | Overrode: added one for claimants | They need to see status, edit and submit |
| Submit confirmation | REST, not Kafka | Accepted a REST and Kafka hybrid | _add yours_ |
| Second look at the brief | - | I asked for it; it found six gaps, such as no team definition | _add yours_ |

## Setup (DRAFT)

- Asked for one feature at a time, with a proposal and my approval before any code.
- Approved the setup proposal: worker and shared contracts wait until the Kafka
  feature, and tables arrive with the feature that needs them.
- Java 21 instead of the proposed 25, because it was the JDK installed and Spring Boot 4 supports it.
- The AI proposed port 5433 for PostgreSQL after checking only 5432. PostgreSQL 11 was
  already using 5433, so the container failed to start. Changed to 15432.
- Bug in the AI's setup: the API started once, then failed on every restart. The database
  user and schema share the name `claims`, so Flyway lost track of its history after V1.
  Found by starting the app a second time; the unit tests could not catch it.
  Fixed with `spring.flyway.default-schema: public`.
