# SCHOOL-ACTIVITY-ATTENDANCE-SYSTEM

A web app for recording class activity attendance. The Class President logs in, creates events, and records who attended by NFC tap or manual entry, with a dashboard of attendance stats.

**Stack:** Java 25, Vaadin Flow 25 and Spring Boot (Maven), with an external SQL database (PostgreSQL / Supabase) planned behind the service interfaces. NFC scanning uses an NFC-capable Android phone.

**Status:** Step 0 (the Spine) is done and locked. It runs on in-memory stubs with fake data; there is no database yet. The six limbs are built next, in the order and with the start gates in `SPINE_PRD.md`, Section 7.

The project is built with a modular "Spine PRD" and a limb-by-limb AI collaboration workflow.

## Where to start

1. Read [`AGENTS.md`](AGENTS.md) (rules for AI tools working in this repo).
2. Read [`SPINE_PRD.md`](SPINE_PRD.md) (the full plan: data contracts, limbs, open decisions).
3. Find your row in the team table (`SPINE_PRD.md`, Section 10).
4. Start every AI chat with the prompts in `SPINE_PRD.md`, Section 11. The first line is always your GitHub username.

## Run it (Step 0)

Requirements: JDK 25 (the Maven wrapper downloads Maven itself).

- Start the app: `./mvnw` (Windows: `mvnw.cmd`), then open <http://localhost:8080>.
- Run the tests: `./mvnw verify`.
- On Linux or macOS, if `./mvnw` is not allowed to run: `chmod +x mvnw`.
