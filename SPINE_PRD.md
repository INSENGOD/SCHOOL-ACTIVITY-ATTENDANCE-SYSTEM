# SPINE PRD — School Activity Attendance System (v0.5)

> **Changes from v0.4:** fixed broken Markdown (unclosed code fence, headings, indented sections); aligned project naming; added Known Risks, Section 9 (Open Decisions register), start gates and acceptance-criteria slots per limb, an `[x]` definition for stub-backed limbs, a Decisions Log, a propose-only `CMD: ATTACH_LIMB` (the Lead Developer applies the lock), a `CODEOWNERS` file, a minimal-edit rule for existing files (Rule 8), and a tests-per-limb rule (Rule 10). Core data contracts are unchanged; unresolved details are marked with the Open Decision (OD) that settles them.

## 1. System Overview & Stack

- **Purpose:** Class activity attendance web application where the Class President logs in, views a dashboard with attendance charts and an "Add Event" action, customizes event info, and records student attendance via NFC tap or manual entry while updating student attendance stats and dashboard metrics in an external database.
- **Tech Stack:**
  - **UI & Web Layer:** Java + Vaadin Flow (plus browser NFC scan bridge for Android/HTTPS where supported)
  - **Backend & Data Layer:** Java service/repository layer + External SQL Database (PostgreSQL / Supabase)
  - **Hardware (linked later):** NFC cards/stickers + NFC-capable Android phone
  - **Version, build tool and framework details:** not yet fixed — see **OD-4**.
- **Repository Mode:** This `SPINE_PRD.md` lives inside the Git repository. AI MUST inspect the actual repository files and `SPINE_PRD.md` before proposing or writing code.

### Known Risks

- **NFC in the browser:** The Web NFC API is limited to supported Android browsers, requires HTTPS and a foreground page, and is built around NDEF-formatted tags. Plain student cards or stickers may not be readable this way. Calling it from Vaadin also needs JavaScript interop. See **OD-10** (feasibility spike). If NFC proves unreliable, MANUAL entry becomes the primary flow.
- **Tag identity is not secure:** An NFC serial can be cloned, or one person can tap for another. This is accepted for class-level attendance unless the team decides otherwise.
- **Backend is the critical path:** Every limb depends on the Lead Developer's `model/`, `service/`, `repository/` and `config/` work. The stub rule (Section 3, Rule 6) exists to keep UI limbs unblocked.

## 2. AI Commands

Teammates invoke these commands when working with AI in the repository:

- `CMD: BUILD_LIMB [Limb Name]` — Inspect the repo, then build ONLY the assigned `ACTIVE TARGET` limb inside its designated file path using current Spine contracts. Check Section 9 first (Rule 9). Include tests per Rule 10.
- `CMD: ADD_FIELD [Entity.fieldName : Type]` — Propose an additive field (with safe default/nullable behavior), check cross-limb effects, and prepare the Spine Extensions Log entry.
- `CMD: CHECK_IMPACT [Proposed Change]` — Analyze how a field, route, or connector change affects `[x]` locked limbs or shared contracts before modifying shared code.
- `CMD: ATTACH_LIMB [Limb Name]` — **Propose-only. Do NOT edit `SPINE_PRD.md` yourself.** Output a ready-to-paste **Attach Proposal** with three parts:
  1. **Section 7 changes:** the completed limb becomes `[x] (**LOCKED**)` and the next `[ ]` limb becomes `**ACTIVE TARGET**`.
  2. **Merge & Review Summary** for Section 8: files added/changed, connectors used, fields added, cross-limb impacts, whether the limb is stub-backed or wired to the real database, and which Open Decisions it relied on.
  3. **Evidence list:** "Verified" (what you actually ran or can see in the repo, such as compile results or test output) and "Not verified" (what you could not check), plus each acceptance criterion marked met / not met / untested. Never claim a check passed unless you ran it.

  The Lead Developer reviews the proposal and applies the change in the PR.

## 3. Strict AI & Collaboration Rules

1. **Repo-First Verification:** Always read `SPINE_PRD.md` and inspect existing classes in `model/` and `service/` before writing code. Never guess signatures or create duplicate models/helpers.
2. **Frozen Checked Limbs (`[x]`):** Any limb marked `[x]` is **LOCKED**. Do NOT modify, refactor, or rewrite files belonging to a `[x]` limb unless a connector or shared field change explicitly requires it — and only after issuing a **Cross-Limb Impact Warning** and receiving Lead Developer approval.
3. **Active Target Only (No Skipping Down the Checklist):** Work ONLY on the single limb marked **ACTIVE TARGET**. Do NOT generate code, routes, or database logic for `FUTURE` unchecked `[ ]` limbs below it on the checklist.
4. **File Ownership & Boundary Rule:** Create new files only inside the assigned limb's designated path/package (see Section 5). If a limb needs a shared model/service method that does not exist yet, propose the interface addition and run `CMD: CHECK_IMPACT` instead of inventing ad-hoc helper classes inside UI views.
5. **Cross-Limb Impact Warning (Mandatory Before Shared/Locked Edits):** Whenever a requested change alters a shared field, route, connector, or `[x]` limb, **stop and output a structured warning** containing:
   - **What is changing:** Exact field, route, or connector name.
   - **Affected limbs & owners:** Which limbs/roles and files are impacted.
   - **Why it must be altered:** Full technical/flow reason for the change.
   - **Risk if uncoordinated:** What breaks or goes out of sync if merged without updating the affected limb.
   - **Safe rollout path:** Safe migration steps (e.g., additive nullable/default field first, Lead Dev & Program Leader sign-off).
6. **Mock/Stub Until Backend Is Ready Rule:** Since the Lead Developer owns the external database/repository layer while PMs build UI limbs, limbs may compile against a clean interface/stub first. **Definition of `[x]`:** a limb is marked `[x]` when it meets its acceptance criteria (Section 7) against the agreed service interfaces and the Lead Developer has reviewed it. Only the Lead Developer changes a limb's checkbox or the `ACTIVE TARGET`; the AI only proposes the change (see `CMD: ATTACH_LIMB`). If it runs on a stub, annotate it `(stub-backed)`. Swapping a stub for the real implementation must not change the interface, so it does not unlock the limb.
7. **Single-Source-of-Truth Sync Rule:** Before starting any `CMD: BUILD_LIMB` or `CMD: ATTACH_LIMB`, always pull the latest `SPINE_PRD.md` from `main` — never build on top of an outdated local Spine copy if another limb just merged.
8. **Complete New Files, Minimal Edits & Lead-Dev-Ready Comments:** For NEW files, output complete, self-contained files/classes rather than partial snippets. For EXISTING files, make the smallest change that does the job, show it as a focused diff or clearly marked changed sections, and do not reformat, rename, or reorganize code you were not asked to change. Add clear comments at connector boundaries (routes, service calls, new fields), and include a plain-English **Merge & Review Summary** in the Attach Proposal on `CMD: ATTACH_LIMB` so the Lead Developer can review PRs fast.
9. **Open Decisions Rule:** Before any `CMD: BUILD_LIMB`, read Section 9. If the task depends on an item whose Status is `OPEN`, STOP: name the item ID, give 2–3 options with trade-offs, and wait for the owner and Lead Developer to decide. Never pick a default silently or hardcode an assumption about an open item.
10. **Tests Per Limb:** Every acceptance criterion in Section 7 must be covered by at least one automated test, or be explicitly marked "manual check" with the steps to perform it. Tests only cover the active limb's own folder. A limb is not ready for an Attach Proposal until its tests pass, and the Evidence list may report test results only if they were actually run.

## 4. Core Data Contracts

Contracts marked **DRAFT** may change until the listed Open Decision is `DECIDED`. After that, changes follow Rules 2 and 5.

- **AdminAccount:** `id`, `username`, `passwordHash`, `role`, `active`
  *(DRAFT: allowed `role` values → OD-3; class ownership → OD-2; hashing → OD-4)*
- **StudentRecord:** `id`, `studentCode`, `fullName`, `nfcSerial`, `eventsAttended`, `eventsMissed`, `attendanceRatePct`
  *(DRAFT: whether the three stats fields are stored or computed, and the formulas → OD-6; who creates students and links `nfcSerial` → OD-5; class membership → OD-2)*
- **EventInfo:** `id`, `name`, `eventDate`, `eventTime`, `description`, `status`
  *(DRAFT: allowed `status` values → OD-3; lifecycle rules → OD-9; class ownership → OD-2)*
- **AttendanceEntry:** `id`, `eventId`, `studentId`, `recordedAt`, `method` (`NFC` | `MANUAL`)
  *(DRAFT: duplicate-entry rule → OD-8)*
- **DashboardSummary:** `totalEventsCreated`, `totalStudents`, `overallAttendancePct`
  *(View model assembled by the service layer, not a stored table. Formula for `overallAttendancePct` → OD-6)*

*(Note: NFC tag serial linking details will be expanded in a later step without breaking existing core fields — see OD-5 and OD-10.)*

## 5. Repository File Structure & Ownership Map

```text
SCHOOL-ACTIVITY-ATTENDANCE-SYSTEM/
├── SPINE_PRD.md                              # Program Leader & Lead Dev (updated on every attach)
├── AGENTS.md                                 # Repo-wide AI operating guide
├── README.md                                 # Project summary (keep wording aligned with this PRD)
├── .github/
│   ├── CODEOWNERS                            # Requires Lead Dev review for Spine and locked paths
│   └── pull_request_template.md              # TO ADD: standard PR checklist for Lead Dev review
└── src/main/java/com/classattendance/
    ├── config/                               # SPINE / Lead Dev: App & database configuration
    ├── model/                                # SPINE / Lead Dev: Core data contracts
    ├── service/                              # SPINE / Lead Dev: Shared service interfaces & rules (stub location → OD-1)
    ├── repository/                           # SPINE / Lead Dev: External DB (Supabase/PostgreSQL) access
    └── ui/
        ├── login/                            # LIMB 1 (Head — PM 1): LoginView.java & auth guard
        ├── dashboard/                        # LIMB 2 (Arm — PM 2): DashboardView.java, charts & Add Event
        ├── event/                            # LIMB 3 (Leg — PM 3): EventDetailView.java & manual attendance
        ├── nfc/                              # LIMB 4 (Organs — PM 4): NFC scan check-in & student stats UI
        └── (reserved)                        # Student roster / tag enrollment — owner and location pending OD-5
```

Tests live in `src/test/java/com/classattendance/`, mirroring the main packages. Each limb adds tests only for its own folder.

Do not create folders or files for a limb until that limb is the `ACTIVE TARGET`.

## 6. Routes & Limb Sockets

| Route | Purpose | Limb |
|-------|---------|------|
| `/login` | President Login (username, password) | 1 |
| `/dashboard` | Admin Dashboard (DashboardSummary, charts, Add Event, event list) | 2 |
| `/events/{eventId}` | Event Workspace (customize EventInfo, NFC scan check-in, MANUAL attendance add, event attendance list) | 3 (hosts a socket for 4) |

**Sockets (pending):**
- The NFC scan check-in on `/events/{eventId}` is built by Limb 4 but displayed inside Limb 3's view. How they connect (for example, a component taking `eventId` and a callback) is **OD-7**. Limb 4 must not edit Limb 3's locked files.
- A route for student roster / stats / tag enrollment is pending **OD-5**.

## 7. Limb Checklist & State Lock

Only the Lead Developer edits the lock state below. The AI proposes changes through `CMD: ATTACH_LIMB`.

- [x] **SPINE v0.5:** Core contracts, file map, commands, rules, and Open Decisions register (LOCKED — use `CMD: CHECK_IMPACT` before altering).
- [ ] **LIMB 1 (Head — President Login & Route Guard): ACTIVE TARGET** (build only this limb now).
  - **Start gate:** OD-1, OD-2, OD-3, OD-4 must be `DECIDED`.
  - **Acceptance criteria:** *Example — owner reviews and edits, Lead Dev approves before `BUILD_LIMB`.*
    - Unauthenticated access to `/dashboard` or `/events/{eventId}` redirects to `/login`.
    - Valid credentials for an active account reach `/dashboard`.
    - Wrong password or an inactive account shows one generic error message.
    - Passwords are never stored or logged in plain text.
    - Logout ends the session and protected pages are not reachable via the browser Back button.
    - Compiles and runs against the `AuthService` interface (stub allowed).
- [ ] **LIMB 2 (Arm — Dashboard, Charts & Add Event):** FUTURE — DO NOT BUILD OR MODIFY.
  - **Start gate:** OD-5, OD-6 `DECIDED`.
  - **Acceptance criteria:** *To be written by the limb owner before `BUILD_LIMB`.*
- [ ] **LIMB 3 (Leg — Event Customization & Manual Attendance):** FUTURE — DO NOT BUILD OR MODIFY.
  - **Start gate:** OD-7, OD-8, OD-9 `DECIDED`.
  - **Acceptance criteria:** *To be written by the limb owner before `BUILD_LIMB`.*
- [ ] **LIMB 4 (Organs — NFC Scan Check-In & Student Stats):** FUTURE — DO NOT BUILD OR MODIFY.
  - **Start gate:** OD-7 `DECIDED` and OD-10 spike result recorded.
  - **Acceptance criteria:** *To be written by the limb owner before `BUILD_LIMB`.*
- **Possible additional limb:** student roster / tag enrollment, to be added or ruled out by **OD-5**.

**Acceptance criteria template (for limb owners):** write 4–6 testable statements covering (a) the main success path, (b) at least one failure case, (c) at least one edge case, and (d) who is allowed to do it. Example form: *"Given [state], when [action], then [observable result]."*

## 8. Spine Extensions & Merge Log

### Spine Extensions (Added Fields)

None yet.

### Decisions Log

None yet. When an Open Decision is resolved, record: ID, date, the decision, who decided, and any contract it changed.

### Merge & Review Summaries (For Lead Developer)

No limbs attached yet. After `CMD: ATTACH_LIMB` produces an Attach Proposal and the Lead Developer approves it, the Lead Developer pastes the Merge & Review Summary here and updates Section 7.

## 9. Open Decisions

These items are intentionally unresolved. Each must be decided by its owner and approved by the Lead Developer **before** the limb in the "Decide before" column starts. When decided, change Status to `DECIDED`, record the outcome in the Decisions Log (Section 8), and run `CMD: CHECK_IMPACT` if it changes a shared contract.

| ID | Decision | Why it matters | Owner | Decide before | Status |
|----|----------|----------------|-------|---------------|--------|
| OD-1 | Service interfaces (`AuthService`, `EventService`, `AttendanceService`, `StudentService`): method signatures plus an in-memory stub implementation | Every limb calls these. Without them each limb invents its own. | ? | Limb 1 | OPEN |
| OD-2 | Scope: single class per president, or multiple classes (needs a `Class` entity)? | Changes `AdminAccount`, `StudentRecord` and `EventInfo` | ? | Limb 1 | OPEN |
| OD-3 | Allowed values for `EventInfo.status` and `AdminAccount.role` | Used by dashboard filters and the route guard | ? | Limb 1 | OPEN |
| OD-4 | Stack basics: Java/Vaadin versions, build tool, test framework, Spring Boot or not, password hashing, how the first president account is created, how DB credentials stay out of the repo | Needed to build and run anything | ? | Limb 1 | OPEN |
| OD-5 | Student roster and tag enrollment: who creates `StudentRecord`s, and how `nfcSerial` gets linked (which screen, which limb) | No limb currently owns this | ? | Limb 2 | OPEN |
| OD-6 | Stats: stored or computed? Formulas for `attendanceRatePct` and `overallAttendancePct`; definition of "missed" | Dashboard and student stats must agree | ? | Limb 2 | OPEN |
| OD-7 | Event screen socket: how Limb 4's NFC panel plugs into Limb 3's `EventDetailView` (e.g. `NfcScanPanel(eventId, callback)`) | Prevents Limb 4 from editing a locked file | ? | Limb 3 | OPEN |
| OD-8 | Duplicate rule: what happens when the same student is recorded twice for one event (DB unique constraint plus UI message) | One rule for NFC and manual entry | ? | Limb 3 | OPEN |
| OD-9 | Event lifecycle: can attendance be added after an event is closed? Who can reopen it? | Affects stats and manual entry | ? | Limb 3 | OPEN |
| OD-10 | NFC feasibility spike: read a serial from the actual cards/stickers on the actual phones, via the browser, into the Java server | Decides whether NFC or manual entry is the main flow | ? | Limb 4 (start the spike early, in parallel) | OPEN |
