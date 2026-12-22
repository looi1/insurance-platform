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
- **Why:** A monolith is appropriate because the project does not need to scale, and with limited time it
  is faster to develop.

### 2. Backend framework: Overrode
- **AI suggested:** .NET.
- **Result:** Spring Boot.
- **Why:** I have experience developing with Spring Boot.

### 3. Background worker: Accepted
- **I asked:** What `claims-worker` is for.
- **AI explained:** It does follow-up work, such as notifications and staff dashboard figures, so
  users never wait for it.
- **Result:** Kept it. It will be added with the Kafka feature.
- **Why:**

### 4. Authorization: Accepted
- **I asked:** For an authorization service to tell claimants and staff apart.
- **AI suggested:** An `auth` module inside the API instead of a separate service.
- **Result:** Used the module.
- **Why:** I suggested this. The AI's structure did not have it.

### 5. Policy lookup: Overrode
- **AI suggested:** A `policy` feature to look up the claimant's policy.
- **Result:** Skipped it. Staff confirm coverage during the assessment.
- **Why:** Policy lookup is not a core feature.

### 6. Staff features: Overrode
- **AI suggested:** Keeping staff actions inside the `claim` feature.
- **Result:** Split them into `assignment` (pick up claims) and `assessment` (review and decide).
- **Why:** The AI put submitting a claim and picking it up in the same `claim` feature. In my opinion it
  is better to split them.

### 7. File uploads: Overrode
- **AI suggested:** Leaving uploads out to save time.
- **Result:** Added a `document` feature for photos and files.
- **Why:** Claimants might need to upload evidence, such as reports and images.

### 8. Claim status: Accepted
- **I asked:** For a claim status.
- **AI understood:** That claimants would change the status themselves, and advised against it.
- **Result:** The claims table has a status, and only the backend changes it.
- **Why:** The AI misunderstood my question. I was asking for a claim status in the table.

### 9. REST and Kafka: Accepted
- **I asked:** For a mix of both, so claimants know straight away that a claim was submitted.
- **AI suggested:** REST for the immediate answer, and Kafka for follow-up work.
- **Result:** Used as suggested.
- **Why:** Claimants need to know straight away whether their claim was submitted successfully.

### 10. Outbox table: Accepted
- **I asked:** What the outbox is for.
- **AI explained:** Events are saved together with the claim and sent to Kafka afterwards, so none
  are lost if Kafka is down.
- **Result:** Kept it in the design.
- **Why:**

### 11. Claimant dashboard: Overrode
- **AI suggested:** A dashboard for staff only.
- **Result:** Added one for claimants to view, edit and submit claims. It reads live data, so a
  new claim appears immediately.
- **Why:** Claimants need to see the status of their claims, edit them and submit new ones.

### 12. Database tables: Challenged
- **I asked:** How many tables we need and why, and what `information_requests` is for.
- **AI suggested:** 11 tables. It explained that this one stores an officer's question and the
  claimant's answer, and suggested the clearer name `claim_questions`.
- **Result:** Kept the tables. Staff pick up claims themselves, recorded in `assignments`.
- **Why:**

### 13. Checking the design against the brief: Accepted
- **I asked:** To go through the brief again and look for anything we missed.
- **AI suggested:** Fixes for six gaps, such as having no definition of a team, and a smaller scope.
- **Result:** Used both.
- **Why:**

### 14. Scope and assumptions: Accepted
- **AI suggested:** Leaving out withdrawing and reassigning claims, real payments and email, fraud
  checks and single sign-on.
- **Assumed:** All officers share one queue, managers can view claims but not decide them, and
  accounts already exist, so there is no sign-up page.
- **Result:** Used as suggested.
- **Why:**

---

## Project setup

### 15. Way of working: Overrode
- **AI suggested:** Building a whole step at a time.
- **Result:** One feature at a time, in small parts, each reviewed by me before the next.
- **Why:** I want to go through each implementation before moving on.

### 16. Commit size: Challenged
- **AI did:** Put several concerns into one commit, such as PostgreSQL, Kafka and documentation.
- **Result:** I asked for them to be separated, so six commits became ten.
- **Why:**

---

## Login (auth)

### 17. Enum name: Overrode
- **AI suggested:** `Role`.
- **Result:** `RoleEnum`.
- **Why:** Clearer naming.

### 18. Login response: Overrode
- **AI suggested:** Returning the user's role to the frontend.
- **Result:** Returns a `staff` true/false value instead.
- **Why:** It is unnecessary to return the role to the frontend, because users would be able to see it and
  that makes the app vulnerable.

### 19. Token in the frontend: Challenged
- **I asked:** Why the frontend needs the token at all.
- **AI explained:** The API keeps no session, so every request must carry the token.
- **Result:** Kept it.
- **Why:**

### 20. Login security: Accepted
- **AI suggested:** The same error for a wrong password and an unknown email, a one-hour token
  holding only the user ID and role, and user rules enforced by the database too.
- **Result:** Used after reviewing the code.
- **Why:**

---

## Claims

### 21. Claim status rules: Accepted
- **AI suggested:** Changing the status only through actions, such as `approve()`, that check the
  current status first.
- **I asked:** For an explanation of `changeStatus` and its exception.
- **Result:** Used as suggested.
- **Why:**

### 22. Markets and currencies: Overrode
- **AI suggested:** Storing a market on every claim, with six markets and their currencies.
- **Result:** Removed both. Every claim uses US dollars for now.
- **Why:** The scope does not say how markets should work, and one currency keeps it simple.

### 23. Locking on claims: Challenged
- **I asked:** Whether pessimistic locking would suit claims better, as they are not updated often.
- **AI explained:** Optimistic locking suits rare conflicts, and each claim has one officer after pickup.
- **Result:** Kept optimistic locking.
- **Why:** conflict is rare in our case

### 24. Masking personal details: Overrode
- **AI suggested:** Returning the policy number, vehicle and address in full to the claim's owner,
  because masked values are harder to edit.
- **Result:** The backend masks them before sending them to the frontend. To see the policy
  number or edit a claim, the owner must first enter the vehicle registration (motor) or
  postcode (property). I changed this from the full address to only the postcode.
- **Why:** masked sentitive informations

### 25. Claimant ID: Challenged
- **I asked:** Whether the claimant ID should be in the URL or stay in the token.
- **AI explained:** It was already in the token. The URL only has the claim ID, and the backend
  checks that the claim belongs to the person in the token.
- **Result:** Kept it in the token.
- **Why:** It is not secure to put it in the URL.

---

## Assignment

### 26. Tracking progress: Overrode
- **AI suggested:** Storing only which officer picked up a claim and when.
- **Result:** Added `last_updated_at`, which shows when the officer last worked on the claim.
- **Why:** So we can check on the progress of each claim.

### 27. Teams: Overrode
- **AI suggested:** Treating all officers as one team.
- **Result:** Each officer belongs to a team. The queue of new claims is still shared.
- **Why:** So we can see each team's workload and performance later.

### 28. Dropping a claim: Overrode
- **AI suggested:** Leaving out any way to move a claim to another officer.
- **Result:** An officer can drop a claim, which puts it back in the queue.
- **Why:** So another officer can pick it up.

---

## Assessment

### 29. Assessment of a dropped claim: Accepted
- **AI suggested:** Keeping the assessment when an officer drops a claim.
- **Result:** The assessment stays with the claim. The next officer sees it, and must save it again before deciding.
- **Why:** So the next officer can continue.

### 30. Manager approval: Overrode
- **AI suggested:** Letting the officer approve any amount alone.
- **Result:** If the officer's approved amount is above 100k, a manager must approve it too.
- **Why:** The claimant fills in an amount, but the officer determines it from the evidence.

### 31. Editing after review has started: Overrode
- **AI suggested:** Letting the claimant edit again if an officer drops the claim.
- **Result:** The claimant can edit only before the first pickup, even if the claim goes back to the queue.
- **Why:** because if first staff drop the claim, the second staff who pick up the claim should be able to carry on from where the first staff drop 

### 32. Kafka for claim updates: Accepted
- **AI suggested:** Publishing an event to Kafka when a claim changes, and saving a notification for the claimant.
- **Result:** The claimant sees a message and the new status on their page without reloading. The officer's own action still uses REST.
- **Why:** The platform needs to notify claimants about updates, and since notifying claimant does not required real time update, kafka is a better option because the system is able to communicate asynchronously without depending directly on each other

## Screens

### 33. Accepting the outcome: Overrode
- **AI suggested:** Letting the officer settle a claim as soon as it is approved.
- **Result:** The claimant must accept the approved amount first. If they decline it, the claim goes back to the officer with their reason.
- **Why:**

### 34. Simple frontend: Accepted
- **AI suggested:** Building only the main screens for claimants, officers and managers.
- **Result:** Each page shows only what that person needs for the next step.
- **Why:** To keep the frontend simple and show only the necessary information.

### 35. Reduced scope: Accepted
- **AI suggested:** Leaving out the separate worker, the outbox table and file uploads, because of the time limit.
- **Result:** The Kafka consumer runs inside the API. If Kafka is down, the claim is saved but the notification is lost.
- **Why:** Time was limited, and the brief needs a working frontend and Kafka more than these. I would add the outbox first with more time.
