# SPINE PRD — School Activity Attendance System (v0.11)

> **Changes from v0.10:** Step 0 (the Spine) is attached and locked (`[x]`, stub-backed); its Merge & Review Summary is in Section 8. The Spine label in Section 7 is corrected (it had been left at v0.9), and the project phase in Section 1 now says the repository holds a runnable app. Section 5 lists `.gitattributes`. No contract or interface changed.
>
> **Changes from v0.9:** The OD-1 service signatures are approved and written into Section 4 (**Core Service Interfaces**), together with how the stubs work, what is deliberately left out, and how to add a method. The Step 0 files are written (root Maven project, `config/`, `model/`, `service/` with stubs, a placeholder start page, tests) but **not yet built or tested**: see the Step 0 build status in Section 7. Step 0 scope is corrected to match what was built (JPA, Flyway, H2 and the PostgreSQL driver are added with the real repository, not in Step 0). Section 5 shows the real file layout. Core contract field names are unchanged.
>
> **Changes from v0.8:** Java 25 replaces Java 21 (the starter project already uses it). Step 0 uses `vaadin-core` (free components only), and Vaadin Charts, a paid component, is not used for now, so Limb 2 shows summary figures instead of charts. New **OD-16** (decided): database access with Spring Data JPA, schema changes by Flyway migrations, H2 for automated tests only. Step 0 scope now includes moving the Vaadin starter project from `app/` to the repository root, renaming its package to `com.classattendance`, and cleaning it up. Section 5 shows `pom.xml` and `.gitignore` at the root. Core contract field names are unchanged. See the PRD Changes Log in Section 8.
>
> **Changes from v0.7:** Open Decisions OD-1, OD-2, OD-3 and OD-4 are now `DECIDED` and recorded in the Decisions Log (Section 8), so the Step 0 start gate is met. The stack is fixed in Section 1. Section 4 notes now reflect the decisions (`role` = `PRESIDENT`; `status` = `UPCOMING` | `ONGOING` | `COMPLETED`; no class-ownership fields; `passwordHash` always a BCrypt hash). Step 0 scope and "done when" are extended (Section 7). Known Risks and Section 12 are updated. A PRD Changes Log is added to Section 8. Core contract field names are unchanged.
>
> **Changes from v0.6:** added two limbs, **Limb 5 (Student Roster & Tag Enrollment)** and **Limb 6 (Student Stats, History Sheet & Export)**; NFC stays Limb 4; added **Rule 13 (Pair Work: up to 2 students per limb)** with sub-tasks and a seat table in Section 10; after Step 0 the Lead Developer may mark **several limbs ACTIVE TARGET at once** so every pair can work in parallel (Rule 3, Section 7); every limb now has a minimum **Scope** and a suggested sub-task split; added routes `/students` and `/students/{studentId}` with an admin-only access rule; added a `StudentStatsView` contract (DRAFT); revised OD-5 and added OD-13 (past events and late roster changes), OD-14 (what is written on the NFC tag) and OD-15 (history sheet export); noted the stack leanings under OD-2 and OD-4; added the roster scale (about 30 students). Core data contracts are otherwise unchanged.

## How to Read This Document

- **Spine:** the shared foundation — this document, the data contracts, and the shared code in `config/`, `model/`, `service/` and `repository/`. Owned by the Lead Developer.
- **Limb:** one vertical slice of the user interface, built inside its own folder under `ui/`.
- **Pair:** a limb may be worked on by **one or two students** (never more). One is the **Limb Owner**; the other is the **Limb Partner** (Rule 13).
- **Sub-task (S1, S2…):** a piece of a limb that one student takes, so a pair does not edit the same files at once.
- **Step 0:** the Lead Developer builds the Spine code first (project skeleton, models, service interfaces, stubs). Limbs wait for it.
- **Open Decision (OD):** something deliberately left undecided, with an owner and a "decide before" point (Section 9).
- **Attach Proposal:** the AI's proposed lock and review summary for a finished item. The Lead Developer applies it.
- **Project phase:** building the limbs. Step 0 (the Spine) is done and locked: the repository holds a runnable app on in-memory stubs, with no database yet. The limbs are built next, as set out in Section 7.
- **Starting a session:** every teammate begins a new AI chat with the prompts in Section 11, including their GitHub username and, on a shared limb, their sub-task (seats are registered in Section 10).

## 1. System Overview & Stack

- **Purpose:** Class activity attendance web application where the Class President logs in, views a dashboard with attendance figures and an "Add Event" action, customizes event info, manages the student roster and NFC tags, and records student attendance via NFC tap or manual entry while updating student attendance stats and dashboard metrics in an external database.
- **Scale:** about 30 students for now. No performance tuning is needed.
- **Tech Stack:**
  - **UI & Web Layer:** Java 25 + Vaadin Flow 25, using `vaadin-core` (free components only; no commercial components such as Charts for now) (plus browser NFC scan bridge for Android/HTTPS where supported)
  - **Application framework:** Spring Boot, in the version that Vaadin 25 requires (currently 4.1 or newer). Exact versions are pinned in `pom.xml` during Step 0, because these versions change quickly. (OD-4, decided)
  - **Build tool & tests:** Maven (`pom.xml`); JUnit 5 through the Spring Boot test starter. UI-level browser tests are deferred and are not part of Step 0. (OD-4, decided)
  - **Backend & Data Layer:** Java service/repository layer inside the same Vaadin/Spring Boot application (no separate backend API) + External SQL Database (PostgreSQL / Supabase). The real repository uses Spring Data JPA (OD-16, decided) and follows Step 0 behind the same interfaces. Schema changes are made with Flyway migrations, never by Hibernate automatically, and the in-memory H2 database is used only for automated tests. These dependencies (JPA, Flyway, H2, PostgreSQL driver) are not part of the Step 0 build; they are added together with the real repository.
  - **Hardware (linked later):** NFC cards/stickers + NFC-capable Android phone
  - **Hosting:** not yet fixed — see **OD-12**.
- **Repository Mode:** This `SPINE_PRD.md` lives inside the Git repository. AI MUST inspect the actual repository files and `SPINE_PRD.md` before proposing or writing code.

### Known Risks

- **NFC in the browser:** The Web NFC API is limited to supported Android browsers, requires HTTPS and a foreground page, and is built around NDEF-formatted tags. Plain student cards or stickers may not be readable this way. Calling it from Vaadin also needs JavaScript interop. See **OD-10** (feasibility spike). If NFC proves unreliable, MANUAL entry becomes the primary flow.
- **Tag identity is not secure:** A tag's content can be copied onto another tag, or one person can tap for another. This is accepted for class-level attendance unless the team decides otherwise.
- **Backend is the critical path:** Every limb depends on the Lead Developer's Step 0 work. The stub rule (Section 3, Rule 6) exists to keep UI limbs unblocked after Step 0.
- **Personal data:** The system stores student names, student serials and attendance records. See Section 12 and **OD-11**.
- **Past-event cases:** Students added or changed after events have already happened can make stats wrong. See **OD-13**.
- **Commercial Vaadin components:** Vaadin Charts and other commercial components need a paid license for every developer who uses them. Step 0 uses `vaadin-core` so they cannot be used by accident. Adding one later is a decision for the Lead Developer, not a limb.
- **Placeholder president account:** For development, Step 0 seeds a fake president account (fake username and password, stored as a BCrypt hash) only in the in-memory stubs or a local profile. Its credentials must be treated as public. It must be removed or replaced before any real deployment, and it must never exist in a real database. (OD-4)

## 2. AI Commands

Teammates invoke these commands when working with AI in the repository. Every session starts with the identity prompt in Section 11 (Rule 11).

- `CMD: STATUS` — **Read-only.** Make no file changes. Output: (1) the project purpose in 2–3 sentences; (2) who you are talking to (username → role, limb seat, and sub-task, or "not identified"); (3) the project phase, the `ACTIVE TARGET` item(s), and whether their start gates are met, listing any `OPEN` decisions that block them; (4) what this teammate can do right now with their role; (5) one suggested next step. Use this when a teammate says "inspect", "where are we", or similar.
- `CMD: BUILD_SPINE [Component]` — **Lead Developer only.** Build Spine-owned code for Step 0 (build file, `config/`, `model/`, `service/` interfaces and stubs, `repository/`) according to Section 4 and the decided Open Decisions. For OD-1, first propose the interface signatures and wait for approval before writing stubs. Follow Rules 4, 8 and 10 (new files complete, minimal edits, tests).
- `CMD: BUILD_LIMB [Limb Name] [sub-task]` — Inspect the repo, then build ONLY the assigned `ACTIVE TARGET` limb (and, on a shared limb, only the named sub-task) inside its designated file path using current Spine contracts. Refuse if Step 0 is not `[x]`. Check Section 9 first (Rule 9). Include tests per Rule 10.
- `CMD: ADD_FIELD [Entity.fieldName : Type]` — Propose an additive field (with safe default/nullable behavior), check cross-limb effects, and prepare the Spine Extensions Log entry. Only the Lead Developer approves it.
- `CMD: CHECK_IMPACT [Proposed Change]` — Analyze how a field, route, or connector change affects `[x]` locked limbs or shared contracts before modifying shared code.
- `CMD: ATTACH_LIMB [Limb Name or STEP 0]` — **Propose-only. Do NOT edit `SPINE_PRD.md` yourself.** Only the Limb Owner (or the Lead Developer for Step 0) may run it. Output a ready-to-paste **Attach Proposal** with three parts:
  1. **Section 7 changes:** the completed item becomes `[x] (**LOCKED**)`.
  2. **Merge & Review Summary** for Section 8: files added/changed (by sub-task, if the limb was shared), connectors used, fields added, cross-limb impacts, whether the limb is stub-backed or wired to the real database, and which Open Decisions it relied on.
  3. **Evidence list:** "Verified" (what you actually ran or can see in the repo, such as compile results or test output) and "Not verified" (what you could not check), plus each acceptance criterion marked met / not met / untested. Never claim a check passed unless you ran it.

  The Lead Developer reviews the proposal and applies the change in the PR.

## 3. Strict AI & Collaboration Rules

1. **Repo-First Verification:** Always read `SPINE_PRD.md` and inspect existing classes in `model/` and `service/` before writing code. Never guess signatures or create duplicate models/helpers.
2. **Frozen Checked Limbs (`[x]`):** Any item marked `[x]` is **LOCKED**. Do NOT modify, refactor, or rewrite files belonging to a `[x]` item unless a connector or shared field change explicitly requires it — and only after issuing a **Cross-Limb Impact Warning** and receiving Lead Developer approval.
3. **Active Targets Only (No Skipping Down the Checklist):** Work ONLY on the item(s) marked **ACTIVE TARGET** that are assigned to you (Section 10). Step 0 is the only active target until it is `[x]`. After that, the Lead Developer may mark several limbs `ACTIVE TARGET` at the same time, each only when its start gate is met. Do NOT generate code, routes, or database logic for items not marked `ACTIVE TARGET`.
4. **File Ownership & Boundary Rule:** Create new files only inside the assigned item's designated path/package (see Section 5). If a limb needs a shared model/service method that does not exist yet, propose the interface addition and run `CMD: CHECK_IMPACT` instead of inventing ad-hoc helper classes inside UI views.
5. **Cross-Limb Impact Warning (Mandatory Before Shared/Locked Edits):** Whenever a requested change alters a shared field, route, connector, or `[x]` item, **stop and output a structured warning** containing:
   - **What is changing:** Exact field, route, or connector name.
   - **Affected limbs & owners:** Which limbs/roles and files are impacted.
   - **Why it must be altered:** Full technical/flow reason for the change.
   - **Risk if uncoordinated:** What breaks or goes out of sync if merged without updating the affected limb.
   - **Safe rollout path:** Safe migration steps (e.g., additive nullable/default field first, Lead Dev & Program Leader sign-off).
6. **Mock/Stub Until Backend Is Ready Rule:** Since the Lead Developer owns the external database/repository layer while students build UI limbs, limbs compile against the interfaces and in-memory stubs delivered by Step 0. **Definition of `[x]`:** an item is marked `[x]` when it meets its acceptance criteria (Section 7, approved by the Lead Developer) against the agreed service interfaces and the Lead Developer has reviewed it. Only the Lead Developer changes an item's checkbox or the `ACTIVE TARGET`; the AI only proposes the change (see `CMD: ATTACH_LIMB`). If it runs on a stub, annotate it `(stub-backed)`. Swapping a stub for the real implementation must not change the interface, so it does not unlock the limb.
7. **Single-Source-of-Truth Sync Rule:** Before starting any `CMD: BUILD_LIMB`, `CMD: BUILD_SPINE` or `CMD: ATTACH_LIMB`, always pull the latest `SPINE_PRD.md` from `main` — never build on top of an outdated local Spine copy if another limb just merged.
8. **Complete New Files, Minimal Edits & Lead-Dev-Ready Comments:** For NEW files, output complete, self-contained files/classes rather than partial snippets. For EXISTING files, make the smallest change that does the job, show it as a focused diff or clearly marked changed sections, and do not reformat, rename, or reorganize code you were not asked to change. Add clear comments at connector boundaries (routes, service calls, new fields), and include a plain-English **Merge & Review Summary** in the Attach Proposal on `CMD: ATTACH_LIMB` so the Lead Developer can review PRs fast.
9. **Open Decisions Rule:** Before any `CMD: BUILD_LIMB` or `CMD: BUILD_SPINE`, read Section 9. If the task depends on an item whose Status is `OPEN`, STOP: name the item ID, give 2–3 options with trade-offs, and wait for the owner and Lead Developer to decide. Never pick a default silently or hardcode an assumption about an open item.
10. **Tests Per Limb:** Every acceptance criterion in Section 7 must be covered by at least one automated test, or be explicitly marked "manual check" with the steps to perform it. Tests only cover the active item's own folder. An item is not ready for an Attach Proposal until its tests pass, and the Evidence list may report test results only if they were actually run.
11. **Identity & Role Check:** At the start of every session the teammate states their GitHub username (Section 11), and on a shared limb their sub-task. If the username is missing, ask for it before doing anything else. Look it up in Section 10. If it is not listed, or its row still holds a placeholder, do not build or edit anything: tell them to ask the Lead Developer to add them (read-only explanations and `CMD: STATUS` are still allowed). Then enforce the role limits in Section 10. For example, a limb Owner or Partner may run `CMD: BUILD_LIMB` only for their own limb, only the Limb Owner may run `CMD: ATTACH_LIMB`, and only the Lead Developer may run `CMD: BUILD_SPINE`. The username is self-declared and the AI cannot verify it; real protection comes from GitHub branch protection and `CODEOWNERS`.
12. **Requests Without a Command:** Pure questions and explanations are fine and change nothing. Any other request that would create or change files without a command (a bug fix, a refactor, "add a button") gets the same treatment as `CMD: BUILD_LIMB`: identity check, only the active item's folder, no locked files, open decisions respected, minimal edits, tests. If it is unclear which limb a request belongs to, ask.
13. **Pair Work (Up to 2 Students Per Limb):**
    - A limb has **one or two** students: the **Limb Owner** (accountable for the limb, runs `CMD: ATTACH_LIMB`, first contact for the Lead Developer) and an optional **Limb Partner**. Never more than two. Both are registered in Section 10.
    - Before building, the Owner and Partner split the limb into **sub-tasks** (S1, S2, …), write them into the limb's acceptance criteria in Section 7, and get the Lead Developer's approval. The "suggested split" in each limb is only a starting point.
    - Each student works on their own sub-task, on their own Git branch, and states it at the start of every AI session. The AI works only on that sub-task's files.
    - Two students must not edit the same file at the same time. If a file is needed by both sub-tasks, one student owns it and the other asks them for the change. If the AI finds that the task needs a file belonging to the partner's sub-task, it STOPs and tells the student to coordinate with their partner first.
    - Each student writes tests for their own sub-task (Rule 10).
    - The partner reviews a student's PR first; the Lead Developer reviews after. If the pair disagrees, the Limb Owner decides inside the limb, and the Lead Developer decides anything that touches the Spine or another limb.
    - A limb with only one student is fine; that student is the Owner and takes all sub-tasks.

## 4. Core Data Contracts

Contracts marked **DRAFT** may change until the listed Open Decision is `DECIDED`. After that, changes follow Rules 2 and 5.

- **AdminAccount:** `id`, `username`, `passwordHash`, `role`, `active`
  *(Decided. OD-2: one row for the single president, no class-ownership field. OD-3: the allowed `role` value is `PRESIDENT`. OD-4: `passwordHash` always holds a BCrypt hash and never plain text. Further changes follow Rules 2, 4 and 5.)*
- **StudentRecord:** `id`, `studentCode`, `fullName`, `nfcSerial`, `eventsAttended`, `eventsMissed`, `attendanceRatePct`
  *(DRAFT: what is written on the NFC tag, and how it relates to `studentCode` and `nfcSerial` → OD-14; whether the three stats fields are stored or computed, and the formulas → OD-6; how students are entered and removed → OD-5; data handling → OD-11; effect of past events → OD-13. No class-membership field: OD-2 is decided.)*
- **EventInfo:** `id`, `name`, `eventDate`, `eventTime`, `description`, `status`
  *(`status` allowed values: `UPCOMING` | `ONGOING` | `COMPLETED` (reference set, decided in OD-3). DRAFT: lifecycle rules, such as whether status is stored or derived and what each state allows → OD-9. No class-ownership field: OD-2 is decided.)*
- **AttendanceEntry:** `id`, `eventId`, `studentId`, `recordedAt`, `method` (`NFC` | `MANUAL`)
  *(DRAFT: duplicate-entry rule → OD-8)*
- **DashboardSummary:** `totalEventsCreated`, `totalStudents`, `overallAttendancePct`
  *(View model assembled by the service layer, not a stored table. Formula for `overallAttendancePct` → OD-6)*
- **StudentStatsView:** `studentId`, `totalAttended`, `totalMissed`, and a history list with one row per event (event name, date, time, `PRESENT` | `MISSED`, `recordedAt`, `method`)
  *(DRAFT view model assembled by the service layer, not a stored table. Required outputs are the total attended, the total missed, and the history sheet. Exact fields and the definition of "missed" → OD-6 and OD-13. Export format → OD-15)*

*(Note: how a tag is linked to a student is decided in OD-14, without breaking existing core fields.)*

*(Persistence: the contracts are stored with Spring Data JPA (OD-16). Storage annotations on `model/` classes do not change field names or types. Any change to them is a Spine change for the Lead Developer.)*

### Core Service Interfaces (OD-1, approved 2026-12-08)

These are the only shared service methods that exist after Step 0. They are the single source of truth for every limb and every AI session: read them here and in `service/` before writing code (Rule 1). Interfaces live in `service/`; the in-memory stubs live in `service/stub/`.

**Types.** All `id` fields are `Long` (null means "not saved yet"). `eventDate` is `LocalDate`, `eventTime` is `LocalTime`, `recordedAt` is `Instant` (UTC, so a server in another time zone cannot shift times). The two percentage fields are `double`. Enums in `model/`: `AdminRole` (`PRESIDENT`), `EventStatus` (`UPCOMING`, `ONGOING`, `COMPLETED`), `AttendanceMethod` (`NFC`, `MANUAL`), `AttendanceStatus` (`PRESENT`, `MISSED`).

```java
interface AuthService {                                   // Limb 1
    Optional<AdminAccount> authenticate(String username, String rawPassword); // empty if wrong password OR inactive: one generic failure
    AdminAccount createPresident(String username, String rawPassword);        // BCrypt-hashes; IllegalStateException if one exists (OD-2)
}
interface EventService {                                  // Limbs 2, 3, 4
    List<EventInfo> listEvents();                         // id order
    Optional<EventInfo> findEvent(Long eventId);
    EventInfo saveEvent(EventInfo event);                 // id == null creates, otherwise updates; unknown id -> IllegalArgumentException
}
interface StudentService {                                // read side only in Step 0
    List<StudentRecord> listStudents();                   // id order
    Optional<StudentRecord> findStudent(Long studentId);
}
interface AttendanceService {                             // Limbs 2, 3, 4, 6
    List<AttendanceEntry> listForEvent(Long eventId);
    AttendanceEntry record(Long eventId, Long studentId, AttendanceMethod method);  // PLACEHOLDER: OD-8, OD-9
    DashboardSummary getDashboardSummary();                                         // PLACEHOLDER: OD-6
    StudentStatsView getStudentStats(Long studentId);                               // PLACEHOLDER: OD-6, OD-13
}
```

**How the stubs work (read this before building a limb).**
- Each stub is a Spring bean that is active unless the `db` profile is on. The real implementations (Spring Data JPA, OD-16) come later under the `db` profile and must not change these interfaces (Rule 6).
- Stubs hold fake data in memory: a few students and events with obviously fake names. Data is lost when the app stops.
- **Placeholder president (development only):** username `president`, password `placeholder-password`. Both are FAKE and PUBLIC, stored only as a BCrypt hash in the stub. They must be removed or replaced before any real deployment (see Known Risks).
- **Placeholder behaviors** are marked `PLACEHOLDER` in the stub code, because they depend on open decisions: `record` applies no duplicate or closed-event rule (OD-8, OD-9); `getDashboardSummary` returns real counts but a fixed `overallAttendancePct` of 0.0 (OD-6); `getStudentStats` returns zeros and an empty history (OD-6, OD-13); the three stats fields on `StudentRecord` are 0 (OD-6). Do not "fix" a placeholder to make a limb work. When its decision is made, the Lead Developer changes it and runs `CMD: CHECK_IMPACT`.
- Passwords: the shared `PasswordEncoder` bean (`config/PasswordConfig`) is BCrypt. A limb injects it and never creates its own.

**Left out on purpose** (each depends on an open decision; the limb that needs it proposes it after the decision): adding, editing and removing students (OD-5, OD-14); looking up a student from a tag (OD-14); deleting, closing or reopening events (OD-9); the NFC panel plug-in (OD-7); history export (OD-15).

**Adding or changing a method.** A limb that needs a method that does not exist stops and proposes it (Rule 4), runs `CMD: CHECK_IMPACT`, and the Lead Developer approves it and records it under Spine Extensions (Section 8). Prefer additive methods. Never change or remove an existing signature without a Cross-Limb Impact Warning (Rule 5).

**Tests.** Stub tests are plain JUnit 5 without Spring (`src/test/java/com/classattendance/service/stub/`). `ApplicationContextTest` is the smoke test that the app starts with the stubs wired. UI tests use the shared browserless context in `BrowserlessContextConfiguration` (test sources), which lets a limb test a view on the server without a browser.

**Running it.** JDK 25. `./mvnw` (Windows: `mvnw.cmd`) starts the app at `http://localhost:8080`, which shows the placeholder start page. `./mvnw verify` runs the tests.

## 5. Repository File Structure & Ownership Map

```text
SCHOOL-ACTIVITY-ATTENDANCE-SYSTEM/
├── SPINE_PRD.md                              # Program Leader & Lead Dev (updated on every attach)
├── AGENTS.md                                 # Repo-wide AI operating guide
├── README.md                                 # Project summary and where to start
├── pom.xml                                   # Maven build file (with mvnw and mvnw.cmd) — Lead Dev, Step 0 (see OD-4)
├── .gitignore                                # Lead Dev, Step 0: keeps build output and local config out of Git
├── Dockerfile                                # Lead Dev, Step 0: container build (to be reviewed with hosting, OD-12)
├── .dockerignore                             # Lead Dev, Step 0: keeps secrets and build output out of the image
├── .gitattributes                            # Lead Dev, Step 0: keeps line endings correct (mvnw = LF, *.cmd = CRLF)
├── .mvn/wrapper/                             # Lead Dev, Step 0: Maven wrapper settings (builds run with ./mvnw)
├── .github/
│   ├── CODEOWNERS                            # Requires Lead Dev review for Spine and locked paths
│   └── pull_request_template.md              # Standard PR checklist for Lead Dev review
└── src/main/java/com/classattendance/
    ├── config/                               # SPINE / Lead Dev: App & database configuration (no secrets in the repo)
    ├── model/                                # SPINE / Lead Dev: Core data contracts
    ├── service/                              # SPINE / Lead Dev: Shared service interfaces & rules (see OD-1); in-memory stubs in service/stub/
    ├── repository/                           # SPINE / Lead Dev: Spring Data JPA repositories (OD-16), added with the real implementation; empty in Step 0
    └── ui/
        ├── StartView.java                    # SPINE placeholder page at "/" (not a limb view); the limbs decide when it is replaced
        ├── login/                            # LIMB 1 (Head): LoginView.java & auth guard
        ├── dashboard/                        # LIMB 2 (Arm): DashboardView.java, summary figures & Add Event
        ├── event/                            # LIMB 3 (Leg): EventDetailView.java & manual attendance
        ├── nfc/                              # LIMB 4 (Organs): NFC scan check-in
        ├── roster/                           # LIMB 5 (Hands): student roster & tag enrollment
        └── stats/                            # LIMB 6 (Eyes): student stats, history sheet & export
```

Tests live in `src/test/java/com/classattendance/`, mirroring the main packages. Each item adds tests only for its own folder.

Do not create folders or files for a limb until that limb is an `ACTIVE TARGET`. Step 0 (Lead Developer) creates the Spine folders and build file. If two limbs need the same NFC bridge code (OD-14), where it lives is decided there.

## 6. Routes & Limb Sockets

| Route | Purpose | Limb |
|-------|---------|------|
| `/login` | President Login (username, password) | 1 |
| `/dashboard` | Admin Dashboard (DashboardSummary figures, Add Event, event list, links to the roster and student stats) | 2 |
| `/events/{eventId}` | Event Workspace (customize EventInfo, NFC scan check-in, MANUAL attendance add, event attendance list) | 3 (hosts a socket for 4) |
| `/students` | Student roster: add, edit and remove students; tag enrollment | 5 |
| `/students/{studentId}` | Student stats: total attended, total missed, and the history sheet, with export | 6 |

**Access rule (decided):** every route except `/login` requires a logged-in admin. Student stats and history sheets are visible only to the admin, through the admin dashboard. There is no student-facing page.

**Sockets (pending):**
- The NFC scan check-in on `/events/{eventId}` is built by Limb 4 but displayed inside Limb 3's view. How they connect (for example, a component taking `eventId` and a callback) is **OD-7**. Limb 4 must not edit Limb 3's files. Because both limbs can work at the same time, the **Lead Developer wires them together in a separate integration PR** once both are `[x]`.
- If tags are written from inside the app, Limb 5 and Limb 4 would share NFC browser code. Who owns it is part of **OD-14**.

## 7. Limb Checklist & State Lock

Only the Lead Developer edits the lock state below. The AI proposes changes through `CMD: ATTACH_LIMB`.

**Parallel work:** after Step 0 is `[x]`, the Lead Developer may mark any limb whose start gate is met as `ACTIVE TARGET`, and several limbs can be active at once. Each limb works in its own folder and compiles against the Step 0 stubs. Until the Lead Developer promotes a limb, it stays `NEXT` and `CMD: BUILD_LIMB` is blocked for it. Each limb has up to two students (Rule 13).

- [x] **SPINE v0.11 (documents):** Core contracts, file map, commands, rules, Open Decisions register, roles, and start prompts (LOCKED — use `CMD: CHECK_IMPACT` before altering).
- [x] **STEP 0 (Spine Scaffolding — Lead Developer):** (**LOCKED**, stub-backed) The shared Spine: Section 4 contracts, the core service interfaces with in-memory stubs, config, and a placeholder start page. Changing it needs `CMD: CHECK_IMPACT`.
  - **Scope:** the build file and a runnable blank Vaadin app (Spring Boot, Maven); `config/` (database settings read from outside the repo, with no secrets in it); `model/` (the contracts in Section 4); `service/` (the core interfaces from OD-1 plus in-memory stubs with a few fake students and events, including a way for `AuthService` to create the president); `repository/` (only a `package-info.java` in Step 0: the real Spring Data JPA repositories, OD-16, are added with the real implementation behind the service interfaces). Also: a root `.gitignore` and `.dockerignore` created before any local config file exists; a committed config template with fake values only; the default profile running on the in-memory stubs; and the placeholder president seeded only in the stubs or a local profile (see Known Risks). **Starting point (done in the 2026-12-08 build):** the Vaadin starter project from `app/` was moved to the repository root and its package renamed from `com.example` to `com.classattendance`, then cleaned up: the Task List example and the Hilla dependency are removed; `vaadin-core` is used instead of the full `vaadin` bundle; `vaadin.allowed-packages` points at the new package; Spring Data JPA, Flyway, H2 and the PostgreSQL driver are NOT in the Step 0 build (they are added with the real repository, OD-16), so no `ddl-auto` setting exists; the Maven wrapper settings file `.mvn/wrapper/maven-wrapper.properties` was missing from the starter and was added; the Dockerfile is moved unchanged and still needs a review (unpinned `jq:latest` image, `prod` profile) when hosting is decided (OD-12); the starter's `LICENSE.md` was not carried over. Java 25 is kept.
  - **Start gate:** OD-1, OD-2, OD-3, OD-4 `DECIDED` (met on 2026-12-06).
  - **Done when:** the project builds and starts; the contracts exist as in Section 4 (with the decisions applied); the core service interfaces (approved by the Lead Developer before any stub is written) and the stubs compile and pass basic tests; no secrets are in the repository; the `.gitignore` and config template exist; the `app/` folder and the starter's example code are gone and the build file is at the repository root; the Lead Developer has approved it.
  - **Build status (2026-12-11):** `./mvnw clean verify` on JDK 26.0.1 compiling with `--release 25`: BUILD SUCCESS, 20 tests, 0 failures, 0 errors (2026-12-11). Manual start: `./mvnw` starts the app and the start page shows at `http://localhost:8080` (reported by the Lead Developer). Stub-backed: no database in the build. Not verified: the Docker build (skipped on purpose; see OD-12) and a run on JDK 25 itself.
- [ ] **LIMB 1 (Head — President Login & Route Guard): ACTIVE TARGET**
  - **Folder:** `ui/login/`
  - **Start gate:** Step 0 is `[x]`.
  - **Scope (minimum):** login screen; route guard for every other route; logout; inactive accounts rejected.
  - **Suggested split for two students:** S1 login screen and its service call; S2 route guard, session handling and logout.
  - **Criteria approved by Lead Dev:** yes
  - **Acceptance criteria:** *(Approved by Lead Dev @INSENGOD on 2026-12-11; solo owner `@jangiboysoromia-tech` takes all sub-tasks S1 & S2)*
    - Given an unauthenticated user, when they navigate to any route except `/login` (such as `/`, `/dashboard`, `/events/1`, `/students`, or `/students/1`), then they are redirected to `/login`.
    - Given valid credentials for an active president account (`AdminAccount.active == true`), when submitted on `/login`, then the user is authenticated and navigated to `/dashboard`.
    - Given an unknown username, a wrong password, or an inactive account (`AdminAccount.active == false`), when submitted on `/login`, then login fails with one generic error message without revealing which field was wrong.
    - Passwords are never stored in session state or written to logs in plain text.
    - Given an authenticated session, when the user triggers logout, then the session is invalidated, the user is redirected to `/login`, and protected pages cannot be accessed via the browser Back button.
    - Compiles and passes automated unit/browserless tests against `AuthService` (stub-backed) inside `src/test/java/com/classattendance/ui/login/`.
  - **Note (OD-4):** Step 0 seeds only a placeholder president for development. Limb 1 proposes how the real first president account is created before any real deployment. Any new route for it (for example a first-run setup screen) is not in Section 6 and needs Lead Developer approval and a route table update. How login uses `passwordHash` (checking, error messages, sessions) is Limb 1's to build; the rule that `passwordHash` is a BCrypt hash belongs to the Spine.
- [ ] **LIMB 2 (Arm — Dashboard, Summary Figures & Add Event): NEXT**
  - **Folder:** `ui/dashboard/`
  - **Start gate:** Step 0 is `[x]`; OD-6 `DECIDED`.
  - **Scope (minimum):** summary figures from `DashboardSummary`, shown with free components (no charts for now; see Known Risks); the event list; an "Add Event" action; navigation to events, the roster and student stats.
  - **Suggested split for two students:** S1 summary figures and their display; S2 event list and Add Event.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner and partner before `BUILD_LIMB`.*
- [ ] **LIMB 3 (Leg — Event Workspace & Manual Attendance): NEXT**
  - **Folder:** `ui/event/`
  - **Start gate:** Step 0 is `[x]`; OD-7, OD-8, OD-9, OD-11 `DECIDED`.
  - **Scope (minimum):** view and edit event details; record attendance by hand for a chosen student; list who attended the event; leave a place for the NFC panel (OD-7).
  - **Suggested split for two students:** S1 event details view and editing; S2 manual attendance and the attendance list.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner and partner before `BUILD_LIMB`.*
- [ ] **LIMB 4 (Organs — NFC Scan Check-In): NEXT**
  - **Folder:** `ui/nfc/`
  - **Start gate:** Step 0 is `[x]`; OD-7, OD-12, OD-14 `DECIDED`; OD-10 spike result recorded.
  - **Scope (minimum):** read a tag in the browser; look the student up from what the tag holds; record the attendance; show clear feedback for success, unknown tag and duplicate tap; fall back gracefully when NFC is not available.
  - **Suggested split for two students:** S1 the browser NFC bridge; S2 tap handling, student lookup and feedback in the UI.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner and partner before `BUILD_LIMB`.*
- [ ] **LIMB 5 (Hands — Student Roster & Tag Enrollment): NEXT**
  - **Folder:** `ui/roster/`
  - **Start gate:** Step 0 is `[x]`; OD-5, OD-11, OD-14 `DECIDED`.
  - **Scope (minimum):** list the roster (about 30 students); add, edit and remove a student; give each student their serial; prepare or link their NFC tag as decided in OD-14.
  - **Suggested split for two students:** S1 roster list and add/edit/remove; S2 tag enrollment.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner and partner before `BUILD_LIMB`.*
- [ ] **LIMB 6 (Eyes — Student Stats, History Sheet & Export): NEXT**
  - **Folder:** `ui/stats/`
  - **Start gate:** Step 0 is `[x]`; OD-6, OD-11, OD-13, OD-15 `DECIDED`.
  - **Scope (minimum):** per student, show the total attended, the total missed, and a history sheet of events; admin-only access (Section 6); export or print the history sheet as decided in OD-15; handle the past-event cases decided in OD-13.
  - **Suggested split for two students:** S1 stats and history view; S2 export and the past-event cases.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner and partner before `BUILD_LIMB`.*

**Acceptance criteria template (for limb owners):** write 4–6 testable statements covering (a) the main success path, (b) at least one failure case, (c) at least one edge case, and (d) who is allowed to do it. Example form: *"Given [state], when [action], then [observable result]."* If two students share the limb, also list the sub-tasks (S1, S2) and say which criteria belong to which.

**Parallel work that is allowed while Step 0 is active:** limb owners and partners may write their acceptance criteria and sub-task splits, and the OD-10 NFC spike and OD-12 hosting work may start. No limb code may be written.

## 8. Spine Extensions & Merge Log

### Spine Extensions (Added Fields)

None yet.

### Decisions Log

When an Open Decision is resolved, record: ID, date, the decision, who decided, and any contract it changed.

| ID | Date | Decision | Decided by | Contract changed |
|----|------|----------|------------|------------------|
| OD-1 | 2026-12-06 | Core scope only. The four services (`AuthService`, `EventService`, `AttendanceService`, `StudentService`) get the core signatures that all limbs need, plus in-memory stubs, including a way for `AuthService` to create the president. The exact signatures are proposed by the AI in `CMD: BUILD_SPINE` and approved by the Lead Developer before any stub is written. Later additions or changes: a limb may propose them; the Lead Developer approves through `CMD: ADD_FIELD` or `CMD: CHECK_IMPACT` (Rules 4 and 5), and they are logged under Spine Extensions. | @INSENGOD (Lead Developer) | None yet (signatures not written) |
| OD-1 (signatures approved) | 2026-12-08 | The signatures in Section 4 (Core Service Interfaces) are approved, including `AttendanceService.record`, `getDashboardSummary` and `getStudentStats` with PLACEHOLDER stub behavior (OD-6, OD-8, OD-9, OD-13). Types: `Long` ids, `LocalDate`, `LocalTime`, `Instant`, `double` percentages. Stubs are the default and the real implementations will use a `db` profile. Held back until their decisions land: student add/edit/remove (OD-5, OD-14), lookup by tag (OD-14), delete/close/reopen events (OD-9), NFC panel (OD-7), export (OD-15). | @INSENGOD (Lead Developer) | Service interfaces defined (see Section 4) |
| OD-2 | 2026-12-06 | Single class, one president. One `AdminAccount` row. No `Class` entity and no class-ownership fields on `AdminAccount`, `StudentRecord` or `EventInfo`. Supporting multiple classes later means adding fields to all three contracts (additive, with a Cross-Limb Impact Warning once limbs are locked). | @INSENGOD (Lead Developer) | Pending class-ownership notes removed from the three contracts (no field changes) |
| OD-3 | 2026-12-06 | Reference values: `AdminAccount.role` = `PRESIDENT` (only value); `EventInfo.status` = `UPCOMING`, `ONGOING`, `COMPLETED` (`CANCELLED` is not included). Limbs may propose changes through `CMD: CHECK_IMPACT`; the Lead Developer approves. Whether status is stored or derived, and what each state allows, stays with OD-9. | @INSENGOD (Lead Developer) | Allowed values added to `AdminAccount.role` and `EventInfo.status` |
| OD-4 | 2026-12-06 | Java 21, Vaadin Flow 25 and Spring Boot (the version Vaadin 25 requires); Maven; JUnit 5; UI-level browser tests deferred. One Vaadin/Spring Boot application with only the database external (no separate backend API). Passwords stored as BCrypt hashes. First president: a placeholder (fake username and password, hashed) seeded only in stubs or a local profile; the real creation is proposed by Limb 1 before any real deployment. DB credentials: environment variables are the real source, plus a git-ignored local config file for development, with a committed template of fake values. The `.gitignore` is created in Step 0 before any local config file. The default profile uses the in-memory stubs. Real values are shared outside the repository and outside chats. | @INSENGOD (Lead Developer) | `AdminAccount.passwordHash` is always a BCrypt hash |
| OD-4 (amended) | 2026-12-06 | Java 25 instead of Java 21 (the starter project already uses it, and Vaadin 25 supports it). `vaadin-core` (free components only) is used instead of the full `vaadin` bundle, and Vaadin Charts (a paid component) is not used for now. | @INSENGOD (Lead Developer) | None |
| OD-16 | 2026-12-06 | Database access: Spring Data JPA. Companion defaults: schema changes by Flyway migrations (no Hibernate automatic schema updates), H2 for automated tests only, PostgreSQL driver for the real database. The in-memory stubs stay the default profile. | @INSENGOD (Lead Developer) | Storage annotations on `model/` classes; no field names or types change |

### PRD Changes Log

Changes from v0.8 onward are logged here. Earlier changes are described in the notes at the top of this document.

| Version | Date | Section | Change | Approved by |
|---------|------|---------|--------|-------------|
| v0.8 | 2026-12-06 | Title, header note | Version raised to v0.8 and a "Changes from v0.7" note added. | @INSENGOD |
| v0.8 | 2026-12-06 | Section 1 | Stack fixed: Java 21, Vaadin Flow 25, Spring Boot, Maven, JUnit 5; no separate backend API; database-access approach still open. | @INSENGOD |
| v0.8 | 2026-12-06 | Known Risks | Added the placeholder president account risk. | @INSENGOD |
| v0.8 | 2026-12-06 | Section 4 | Removed resolved OD-2, OD-3 and OD-4 notes; recorded `PRESIDENT`, the three `status` values and the BCrypt rule. No field names changed. | @INSENGOD |
| v0.8 | 2026-12-06 | Section 7 | Spine label set to v0.8; Step 0 scope and "done when" extended; Limb 1 note added about the president account. | @INSENGOD |
| v0.8 | 2026-12-06 | Section 8 | Decisions Log filled for OD-1 to OD-4; this changes log added. | @INSENGOD |
| v0.8 | 2026-12-06 | Section 9 | OD-1 to OD-4 set to `DECIDED` with owner @INSENGOD; the leaning notes under OD-2 and OD-4 removed. | @INSENGOD |
| v0.8 | 2026-12-06 | Section 12 | Secrets bullet expanded with the credentials convention. | @INSENGOD |
| v0.9 | 2026-12-06 | Title, header note | Version raised to v0.9 and a "Changes from v0.8" note added. | @INSENGOD |
| v0.9 | 2026-12-06 | Section 1, Known Risks | Java 25; `vaadin-core` and no commercial components; database access with Spring Data JPA, Flyway and H2 for tests only; commercial-components risk added. | @INSENGOD |
| v0.9 | 2026-12-06 | Sections 1, 5, 6, 7 | Charts removed from Limb 2's scope for now; Limb 2 shows summary figures. | @INSENGOD |
| v0.9 | 2026-12-06 | Section 4 | Persistence note added. No field names changed. | @INSENGOD |
| v0.9 | 2026-12-06 | Section 5 | File tree shows `pom.xml` and `.gitignore` at the repository root. | @INSENGOD |
| v0.9 | 2026-12-06 | Section 7 | Spine label set to v0.9; Step 0 scope and "done when" extended with the move and cleanup of the starter project. | @INSENGOD |
| v0.9 | 2026-12-06 | Section 8 | Decisions Log: OD-4 amendment and OD-16 added. | @INSENGOD |
| v0.9 | 2026-12-06 | Section 9 | OD-16 added as `DECIDED`. | @INSENGOD |
| v0.10 | 2026-12-08 | Title, header note | Version raised to v0.10 and a "Changes from v0.9" note added. | @INSENGOD |
| v0.10 | 2026-12-08 | Section 4 | Added "Core Service Interfaces" (approved signatures, types, stub behavior, placeholder rules, what is left out, how to add a method, tests, how to run). | @INSENGOD |
| v0.10 | 2026-12-08 | Section 5 | File tree updated: Dockerfile, `.dockerignore`, `.mvn/wrapper/`, `StartView.java`, `service/stub/`, repository note. | @INSENGOD |
| v0.10 | 2026-12-08 | Section 1, Section 7 | Step 0 scope corrected to what was built (JPA, Flyway, H2, PostgreSQL driver deferred to the real repository); Step 0 build status added (not yet verified). | @INSENGOD |
| v0.10 | 2026-12-08 | Section 8 | Decisions Log: OD-1 signatures approved. This changes log extended. | @INSENGOD |
| v0.11 | 2026-12-11 | Title, header note | Version raised to v0.11 and a "Changes from v0.10" note added. | @INSENGOD |
| v0.11 | 2026-12-11 | Section 7 | Step 0 set to `[x]` (LOCKED, stub-backed); Build status updated; Spine label corrected to v0.11. | @INSENGOD |
| v0.11 | 2026-12-11 | Section 8 | Merge & Review Summary for Step 0 added. | @INSENGOD |
| v0.11 | 2026-12-11 | Section 5 | `.gitattributes` added to the file tree. | @INSENGOD |
| v0.11 | 2026-12-11 | Section 1 | Project phase updated: the repository now holds a runnable app on stubs. | @INSENGOD |

### Merge & Review Summaries (For Lead Developer)

After `CMD: ATTACH_LIMB` produces an Attach Proposal and the Lead Developer approves it, the Lead Developer pastes the Merge & Review Summary here and updates Section 7.

**STEP 0 — Spine Scaffolding (Lead Developer) — attached 2026-12-11 — stub-backed**

- **Files added:**
  - Root: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `Dockerfile` (moved unchanged), `.gitignore`, `.dockerignore`, `.gitattributes`.
  - `src/main/java/com/classattendance/`: `Application`; `config/PasswordConfig`; `model/` (`AdminAccount`, `StudentRecord`, `EventInfo`, `AttendanceEntry`, `DashboardSummary`, `StudentStatsView`, and enums `AdminRole`, `EventStatus`, `AttendanceMethod`, `AttendanceStatus`); `service/` (`AuthService`, `EventService`, `StudentService`, `AttendanceService`); `service/stub/` (one in-memory stub per service); `repository/package-info`; `ui/StartView`.
  - `src/main/resources/`: `application.properties`, `application-local.properties.example`.
  - `src/test/java/com/classattendance/`: `ApplicationContextTest`, `BrowserlessContextConfiguration`, and four stub tests.
- **Files changed:** `SPINE_PRD.md`, `AGENTS.md`, `README.md`.
- **Files removed:** the Vaadin starter folder `app/` (including its Task List example and Hilla dependency).
- **Connectors used:** none. One placeholder route `/` (`StartView`); no sockets wired.
- **Fields added:** none beyond Section 4. Enums and the nested record `StudentStatsView.HistoryRow` were added to express the existing contracts.
- **Cross-limb impacts:** none (no limb is attached yet). Interfaces approved in OD-1 (Section 4, Core Service Interfaces).
- **Stub-backed or real database:** stub-backed. The build has no database dependency; the real repository (Spring Data JPA, OD-16) is added later behind the same interfaces.
- **Open Decisions relied on:** OD-1, OD-2, OD-3, OD-4, OD-16 (all `DECIDED`). Stub placeholders depend on OPEN items: OD-6, OD-8, OD-9, OD-13.
- **Deviations from the plan:** JPA, Flyway, H2 and the PostgreSQL driver are not in the Step 0 build; `repository/` is empty; no theme stylesheet is applied; the Dockerfile is unchanged and not yet reviewed or built (OD-12).
- **Follow-ups (not blocking):** review the Dockerfile and run a Docker build when hosting is decided (OD-12); remove or replace the placeholder president before any real deployment; choose a theme; confirm a build on JDK 25.

## 9. Open Decisions

These items are intentionally unresolved. Each must be decided by its owner and approved by the Lead Developer **before** the item in the "Decide before" column starts. When decided, change Status to `DECIDED`, record the outcome in the Decisions Log (Section 8), and run `CMD: CHECK_IMPACT` if it changes a shared contract. Where a "leaning" is noted, it is only the current direction and still needs a decision.

| ID | Decision | Why it matters | Owner | Decide before | Status |
|----|----------|----------------|-------|---------------|--------|
| OD-1 | Service interfaces (`AuthService`, `EventService`, `AttendanceService`, `StudentService`): method signatures plus an in-memory stub implementation | Every limb calls these. Without them each limb invents its own. | @INSENGOD | Step 0 | DECIDED (see Section 8) |
| OD-2 | Scope: single class per president, or multiple classes (needs a `Class` entity)? | Changes `AdminAccount`, `StudentRecord` and `EventInfo` | @INSENGOD | Step 0 | DECIDED (see Section 8) |
| OD-3 | Allowed values for `EventInfo.status` and `AdminAccount.role` | Used by dashboard filters and the route guard | @INSENGOD | Step 0 | DECIDED (see Section 8) |
| OD-4 | Stack basics: Java/Vaadin versions, build tool, test framework, Spring Boot or not, password hashing, how the first president account is created, how DB credentials stay out of the repo. | Needed to build and run anything | @INSENGOD | Step 0 | DECIDED (see Section 8) |
| OD-5 | Roster entry (revised): student ownership now sits with Limb 5. Decide how the roster of about 30 is first loaded (manual entry only, or also a CSV import), and how a student is removed or deactivated | Limb 5 and Limb 3 both need students to exist | ? | Limb 5 | OPEN |
| OD-6 | Stats: stored or computed? Formulas for `attendanceRatePct` and `overallAttendancePct`; definition of "missed" | Dashboard and student stats must agree | ? | Limb 2 and Limb 6 | OPEN |
| OD-7 | Event screen socket: how Limb 4's NFC panel plugs into Limb 3's `EventDetailView` (e.g. `NfcScanPanel(eventId, callback)`), and how the Lead Developer integrates them | Prevents Limb 4 from editing Limb 3's files | ? | Limb 3 and Limb 4 | OPEN |
| OD-8 | Duplicate rule: what happens when the same student is recorded twice for one event (DB unique constraint plus UI message) | One rule for NFC and manual entry | ? | Limb 3 | OPEN |
| OD-9 | Event lifecycle: can attendance be added after an event is closed? Who can reopen it? | Affects stats and manual entry | ? | Limb 3 | OPEN |
| OD-10 | NFC feasibility spike: write a student serial to a tag, then read it back, on the actual cards/stickers and phones, via the browser, into the Java server | Decides whether NFC or manual entry is the main flow | ? | Limb 4 (start early, in parallel) | OPEN |
| OD-11 | Student data handling: who can view names and student serials, how long records are kept, and how consent/notice is handled with the school (see Section 12) | The system stores personal data about students | ? | Limbs 3, 5 and 6 | OPEN |
| OD-12 | Hosting and an HTTPS address that a phone can open, for testing NFC and for real use | Web NFC needs HTTPS and a real phone; `localhost` on a laptop is not enough | ? | Limb 4 (needed earlier for the OD-10 spike) | OPEN |
| OD-13 | Past events and late roster changes: how do "attended", "missed" and the history sheet behave when a student is added to the roster after an event has already happened, is removed or deactivated, or gets a replacement tag? Write the answer, and cover it with tests. | Wrong stats make the proof unreliable | ? | Limb 6 | OPEN |
| OD-14 | What is written on an NFC tag. Direction from the Program Leader: the student's serial is written onto the tag, and a tap looks the student up by it. Still to decide: a system-generated serial or an existing ID number; how it relates to `studentCode` and `nfcSerial`; whether tags are written in the app or with an outside writer app; replacing a lost tag; locking tags read-only; and, if written in the app, which limb owns the shared NFC browser code | Limbs 4 and 5 depend on it | ? | Limbs 4 and 5 | OPEN |
| OD-15 | History sheet export: format (CSV, printable page, or both), which columns, and which personal data it may include | The sheet is the proof of attendance and contains personal data | ? | Limb 6 | OPEN |
| OD-16 | Database access: how the real repository talks to PostgreSQL/Supabase (JPA, JDBC or another approach) | The starter project had quietly picked JPA and H2; every limb's data goes through the repository | @INSENGOD | Step 0 (real repository follows) | DECIDED (see Section 8) |

## 10. Team & Roles

The AI looks up the teammate's GitHub username here (Rule 11). **Fill in the placeholders before the first session.** Use GitHub usernames; real names are optional, and are best left out if the repository is public. The Program Leader and Lead Developer may be the same person.

### Leadership

| Role | GitHub username | Owns | May run |
|------|-----------------|------|---------|
| Program Leader | @INSENGOD | Approves changes to this PRD together with the Lead Developer | `STATUS`, `CHECK_IMPACT` |
| Lead Developer | @INSENGOD | Step 0 and all Spine code (`config/`, `model/`, `service/`, `repository/`); reviews PRs; promotes limbs to `ACTIVE TARGET`; applies locks; integrates sockets; approves Open Decisions, new fields, sub-task splits and acceptance criteria | All commands |

### Limb seats (up to two students per limb)

| Limb | Folder | Limb Owner (GitHub username) | Limb Partner (GitHub username, optional) |
|------|--------|------------------------------|------------------------------------------|
| 1 (Head) | `ui/login/` | @jangiboysoromia-tech | @n/a |
| 2 (Arm) | `ui/dashboard/` | @langitanreydene-hub | @RJAlutaya-hash |
| 3 (Leg) | `ui/event/` | @rizaalutaya-hash | @langitanreydene-hub |
| 4 (Organs) | `ui/nfc/` | @jangiboysoromia-tech | @n/a |
| 5 (Hands) | `ui/roster/` | @kitgella10-hash | @cenciljessieemmanuel-glitch |
| 6 (Eyes) | `ui/stats/` | @cenciljessieemmanuel-glitch | @kitgella10-hash |

**What a limb Owner or Partner may run:**
- `STATUS` and `CHECK_IMPACT`.
- `ADD_FIELD` (a proposal only).
- `BUILD_LIMB` for their own limb and their own sub-task.
- `ATTACH_LIMB` for their own limb: **Owner only.**

Notes:
- A limb may have just one student. Leave the Partner cell empty, and remove unused limbs' rows or leave their placeholders until they are assigned.
- Anyone may ask for `CMD: STATUS` and may ask questions about the project.
- Seat changes happen only with the Lead Developer's approval, by editing this table in a PR.
- The AI cannot verify who is typing. Treat the username as a label that keeps the AI organized, not as security. Real access control is GitHub branch protection and `CODEOWNERS`.

## 11. How to Start a Session

The AI does not remember earlier chats. **Every new chat must begin with the teammate's GitHub username** so the AI knows who you are, which limb is yours, and what you may do (Rule 11). On a limb shared by two students, also say **which sub-task** is yours.

**Before you start:** make sure the AI can see the repository. In a tool that opens the repo folder, pull the latest `main` first. In a plain chat, upload a fresh ZIP of `main` (or paste `AGENTS.md` and `SPINE_PRD.md`) and say so.

**1. Orientation (anyone, first prompt of any chat):**

```text
I am @YOUR-GITHUB-USERNAME.
Read AGENTS.md and SPINE_PRD.md fully, then run CMD: STATUS.
```

**2. Build your limb (Owner or Partner, when your limb is an ACTIVE TARGET):**

```text
I am @YOUR-GITHUB-USERNAME (Limb [number]).
My sub-task: [S1 or S2 and its name, or "whole limb" if I work alone].
I have pulled the latest main.
CMD: BUILD_LIMB [Limb Name]
```

**3. Build Spine code (Lead Developer, Step 0):**

```text
I am @YOUR-GITHUB-USERNAME. I have pulled the latest main.
CMD: BUILD_SPINE [Component]
```

**4. Propose a new field:**

```text
I am @YOUR-GITHUB-USERNAME (Limb [number]).
CMD: ADD_FIELD [Entity.fieldName : Type]
```

**5. Check a change before making it:**

```text
I am @YOUR-GITHUB-USERNAME (Limb [number]).
CMD: CHECK_IMPACT [describe the change]
```

**6. Work out an Open Decision (the AI gives options; you decide):**

```text
I am @YOUR-GITHUB-USERNAME. Help me think through OD-[number].
Give me options and trade-offs. Do not decide for me.
```

**7. Finish your limb (Limb Owner only; the AI proposes the lock, the Lead Developer applies it):**

```text
I am @YOUR-GITHUB-USERNAME (Limb [number], Owner).
CMD: ATTACH_LIMB [Limb Name]
Here is my test output and my partner's: [paste it, so the AI can list it as Verified]
```

**What a good session start looks like:** the AI confirms your username, limb seat and sub-task first, tells you the current ACTIVE TARGET(s), and stops if you are not listed, if the target is not yours, or if an Open Decision is blocking the work.

**Good habits:**
- One sub-task per chat. Start a new chat when you switch tasks.
- If you share a limb, never edit your partner's files. Ask them, or ask the Lead Developer.
- Never paste passwords, database URLs or other secrets into a chat.
- Use fake student data for testing.
- If the AI wants to edit a file outside your limb's folder, say no and ask it to run `CMD: CHECK_IMPACT` instead.

## 12. Data Handling & Privacy (Draft)

This system stores personal data about students (names, student serials, and attendance records). This section is a **draft for the team to review**, not legal advice. Open item: **OD-11**.

- **Collect the minimum:** store only what the contracts in Section 4 require.
- **Limit who can see it:** only the logged-in admin sees student names, student serials, stats or history sheets. No student data on public or unauthenticated pages, and no student-facing stats page.
- **Keep the tag minimal:** write only the student's serial on an NFC tag — never a name or other personal details (OD-14).
- **Exports are personal data:** a downloaded or printed history sheet leaves the app. Decide what it may contain (OD-15) and treat it with the same care.
- **Keep it out of logs and chats:** do not print student names or student serials in application logs, and use fake data in tests and AI chats.
- **Secrets stay out of the repository:** database credentials come from environment variables, with a git-ignored local config file for development (OD-4). The repository holds only a template with fake values. Real values are shared outside the repository and outside chats. The default profile runs on the in-memory stubs, so credentials are only needed once the real repository exists. If a real secret is ever committed or pasted somewhere public, treat it as exposed and change it.
- **No real placeholder accounts in production:** the fake president account used in development is removed or replaced before any real deployment (see Known Risks).
- **To decide (OD-11):** who beyond the Class President may view the data, how long records are kept, and how students are informed and consent is handled with the school.
- **Check the rules that apply to you:** confirm with your school and adviser which data privacy rules apply (for example, the Philippines' Data Privacy Act of 2012) before storing real student data.
