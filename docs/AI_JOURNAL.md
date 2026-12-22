# AI working journal

A running log of how I worked with AI (Claude Code) on this project.

- **Accepted:** I used the AI's suggestion.
- **Challenged:** I questioned it before deciding.
- **Overrode:** I chose something different.

---

## Design

### 1. Architecture: Accepted
- **I asked:** Recommend an architecture, and whether to use a monolith or microservices.
- **AI suggested:** A modular monolith, plus a small background worker connected by Kafka.
- **Result:** Used as suggested.
- **Why:** Time is limited, and the project does not need to scale yet.

### 2. Backend framework: Overrode
- **AI suggested:** .NET.
- **Result:** Spring Boot.
- **Why:** I have experience with Spring Boot.

### 3. Authorization: Accepted
- **I asked:** For an authorization service to tell claimants and staff apart.
- **AI suggested:** An `auth` module inside the API instead of a separate service.
- **Result:** Used the module.
- **Why:**

### 4. Policy lookup: Overrode
- **AI suggested:** A `policy` feature to look up the claimant's policy.
- **Result:** Skipped it. Staff confirm coverage during the assessment.
- **Why:** The scope is for staff to assess whether a claim is legitimate.

### 5. Staff features: Overrode
- **AI suggested:** Keeping staff actions inside the `claim` feature.
- **Result:** Split them into `assignment` (pick up claims) and `assessment` (review and decide).
- **Why:** They are different features. `claim` should focus on the claimant.

### 6. File uploads: Overrode
- **AI suggested:** Leaving uploads out to save time.
- **Result:** Added a `document` feature for photos and files.
- **Why:** Claimants need to provide additional information, such as a picture or file.

### 7. Claim status: Accepted
- **I asked:** To let claimants update the claim status.
- **AI suggested:** Claimants only perform actions, such as submitting; the backend sets the status.
- **Result:** Used the AI's approach.
- **Why:**

### 8. REST and Kafka: Accepted
- **I asked:** For a mix of both, so claimants know straight away that a claim was submitted.
- **AI suggested:** REST for the immediate answer, and Kafka for follow-up work.
- **Result:** Used as suggested.
- **Why:** Claimants need to know straight away whether their claim was submitted successfully.

### 9. Claimant dashboard: Overrode
- **AI suggested:** A dashboard for staff only.
- **Result:** Added one for claimants to view, edit and submit claims.
- **Why:** Claimants need to see the status of their claims, edit them and submit new ones.

### 10. Checking the design against the brief: Accepted
- **I asked:** To go through the brief again and look for anything we missed.
- **AI suggested:** Fixes for six gaps, such as having no definition of a team, and a smaller scope.
- **Result:** Used both.
- **Why:**

---

## Project setup

### 11. Way of working: Overrode
- **AI suggested:** Building a whole step at a time.
- **Result:** One feature at a time, in small parts, each reviewed by me before the next.
- **Why:** I want to go through each implementation before moving on.

### 12. Commit size: Challenged
- **AI did:** Put several concerns into one commit, such as PostgreSQL, Kafka and documentation.
- **Result:** I asked for them to be separated, so six commits became ten.
- **Why:**

### 13. Mistakes the AI made
- **Port clash:** It chose port 5433 for PostgreSQL, which was already in use. Changed to 15432.
- **Restart bug:** The API started once, then failed on every restart, because Flyway lost
  track of its history. Fixed by setting Flyway's schema explicitly.
- **What I learned:**

---

## Login (auth)

### 14. Enum name: Overrode
- **AI suggested:** `Role`.
- **Result:** `RoleEnum`.
- **Why:** The file only holds a fixed enum, so I prefer a name that says so.

### 15. Login response: Overrode
- **AI suggested:** Returning the user's role to the frontend.
- **Result:** Returns a `staff` true/false value instead.
- **Why:** The logic that decides who can access a feature should stay in the backend.

### 16. Token in the frontend: Challenged
- **I asked:** Why the frontend needs the token at all.
- **AI explained:** The API keeps no session, so every request must carry the token.
- **Result:** Kept it.
- **Why:**
