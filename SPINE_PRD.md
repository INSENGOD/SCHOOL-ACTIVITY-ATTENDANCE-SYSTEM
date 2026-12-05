# SPINE PRD — School Activity Attendance System (v0.6)

> **Changes from v0.5:** added "How to Read This Document"; added `CMD: STATUS` and `CMD: BUILD_SPINE`; added Rules 11 (Identity & Role Check) and 12 (Requests Without a Command); added **Step 0 (Spine Scaffolding)** as the first active target, so Limb 1 now waits for it; added an "approved by Lead Dev" flag on every limb's acceptance criteria; added OD-11 (privacy) and OD-12 (hosting/HTTPS); added Section 10 (Team & Roles), Section 11 (How to Start a Session), and Section 12 (Data Handling & Privacy, draft); added a build file and test folder to the file map. Core data contracts are unchanged.

## How to Read This Document

- **Spine:** the shared foundation — this document, the data contracts, and the shared code in `config/`, `model/`, `service/` and `repository/`. Owned by the Lead Developer.
- **Limb:** one vertical slice of the user interface, built by one PM inside its own folder under `ui/`.
- **Step 0:** the Lead Developer builds the Spine code first (project skeleton, models, service interfaces, stubs). Limbs wait for it.
- **Open Decision (OD):** something deliberately left undecided, with an owner and a "decide before" point (Section 9).
- **Attach Proposal:** the AI's proposed lock and review summary for a finished limb. The Lead Developer applies it.
- **Project phase:** planning. The repository currently holds documents only; there is no source code yet. That is expected, not an error.
- **Starting a session:** every teammate begins a new AI chat with the prompts in Section 11, including their GitHub username (registered in Section 10).

## 1. System Overview & Stack

- **Purpose:** Class activity attendance web application where the Class President logs in, views a dashboard with attendance charts and an "Add Event" action, customizes event info, and records student attendance via NFC tap or manual entry while updating student attendance stats and dashboard metrics in an external database.
- **Tech Stack:**
  - **UI & Web Layer:** Java + Vaadin Flow (plus browser NFC scan bridge for Android/HTTPS where supported)
  - **Backend & Data Layer:** Java service/repository layer + External SQL Database (PostgreSQL / Supabase)
  - **Hardware (linked later):** NFC cards/stickers + NFC-capable Android phone
  - **Version, build tool, test framework and framework details:** not yet fixed — see **OD-4**.
  - **Hosting:** not yet fixed — see **OD-12**.
- **Repository Mode:** This `SPINE_PRD.md` lives inside the Git repository. AI MUST inspect the actual repository files and `SPINE_PRD.md` before proposing or writing code.

### Known Risks

- **NFC in the browser:** The Web NFC API is limited to supported Android browsers, requires HTTPS and a foreground page, and is built around NDEF-formatted tags. Plain student cards or stickers may not be readable this way. Calling it from Vaadin also needs JavaScript interop. See **OD-10** (feasibility spike). If NFC proves unreliable, MANUAL entry becomes the primary flow.
- **Tag identity is not secure:** An NFC serial can be cloned, or one person can tap for another. This is accepted for class-level attendance unless the team decides otherwise.
- **Backend is the critical path:** Every limb depends on the Lead Developer's Step 0 work. The stub rule (Section 3, Rule 6) exists to keep UI limbs unblocked after Step 0.
- **Personal data:** The system stores student names, codes and NFC serials. See Section 12 and **OD-11**.

## 2. AI Commands

Teammates invoke these commands when working with AI in the repository. Every session starts with the identity prompt in Section 11 (Rule 11).

- `CMD: STATUS` — **Read-only.** Make no file changes. Output: (1) the project purpose in 2–3 sentences; (2) who you are talking to (username → role and owned limb, or "not identified"); (3) the project phase, the `ACTIVE TARGET`, and whether its start gate is met, listing any `OPEN` decisions that block it; (4) what this teammate can do right now with their role; (5) one suggested next step. Use this when a teammate says "inspect", "where are we", or similar.
- `CMD: BUILD_SPINE [Component]` — **Lead Developer only.** Build Spine-owned code for Step 0 (build file, `config/`, `model/`, `service/` interfaces and stubs, `repository/`) according to Section 4 and the decided Open Decisions. For OD-1, first propose the interface signatures and wait for approval before writing stubs. Follow Rules 4, 8 and 10 (new files complete, minimal edits, tests).
- `CMD: BUILD_LIMB [Limb Name]` — Inspect the repo, then build ONLY the assigned `ACTIVE TARGET` limb inside its designated file path using current Spine contracts. Refuse if Step 0 is not `[x]`. Check Section 9 first (Rule 9). Include tests per Rule 10.
- `CMD: ADD_FIELD [Entity.fieldName : Type]` — Propose an additive field (with safe default/nullable behavior), check cross-limb effects, and prepare the Spine Extensions Log entry. Only the Lead Developer approves it.
- `CMD: CHECK_IMPACT [Proposed Change]` — Analyze how a field, route, or connector change affects `[x]` locked limbs or shared contracts before modifying shared code.
- `CMD: ATTACH_LIMB [Limb Name or STEP 0]` — **Propose-only. Do NOT edit `SPINE_PRD.md` yourself.** Output a ready-to-paste **Attach Proposal** with three parts:
  1. **Section 7 changes:** the completed item becomes `[x] (**LOCKED**)` and the next `[ ]` item becomes `**ACTIVE TARGET**`.
  2. **Merge & Review Summary** for Section 8: files added/changed, connectors used, fields added, cross-limb impacts, whether the limb is stub-backed or wired to the real database, and which Open Decisions it relied on.
  3. **Evidence list:** "Verified" (what you actually ran or can see in the repo, such as compile results or test output) and "Not verified" (what you could not check), plus each acceptance criterion marked met / not met / untested. Never claim a check passed unless you ran it.

  The Lead Developer reviews the proposal and applies the change in the PR.

## 3. Strict AI & Collaboration Rules

1. **Repo-First Verification:** Always read `SPINE_PRD.md` and inspect existing classes in `model/` and `service/` before writing code. Never guess signatures or create duplicate models/helpers.
2. **Frozen Checked Limbs (`[x]`):** Any item marked `[x]` is **LOCKED**. Do NOT modify, refactor, or rewrite files belonging to a `[x]` item unless a connector or shared field change explicitly requires it — and only after issuing a **Cross-Limb Impact Warning** and receiving Lead Developer approval.
3. **Active Target Only (No Skipping Down the Checklist):** Work ONLY on the single item (Step 0 or a limb) marked **ACTIVE TARGET**. Do NOT generate code, routes, or database logic for `FUTURE` or `NEXT` unchecked `[ ]` items below it on the checklist.
4. **File Ownership & Boundary Rule:** Create new files only inside the assigned item's designated path/package (see Section 5). If a limb needs a shared model/service method that does not exist yet, propose the interface addition and run `CMD: CHECK_IMPACT` instead of inventing ad-hoc helper classes inside UI views.
5. **Cross-Limb Impact Warning (Mandatory Before Shared/Locked Edits):** Whenever a requested change alters a shared field, route, connector, or `[x]` item, **stop and output a structured warning** containing:
   - **What is changing:** Exact field, route, or connector name.
   - **Affected limbs & owners:** Which limbs/roles and files are impacted.
   - **Why it must be altered:** Full technical/flow reason for the change.
   - **Risk if uncoordinated:** What breaks or goes out of sync if merged without updating the affected limb.
   - **Safe rollout path:** Safe migration steps (e.g., additive nullable/default field first, Lead Dev & Program Leader sign-off).
6. **Mock/Stub Until Backend Is Ready Rule:** Since the Lead Developer owns the external database/repository layer while PMs build UI limbs, limbs compile against the interfaces and in-memory stubs delivered by Step 0. **Definition of `[x]`:** an item is marked `[x]` when it meets its acceptance criteria (Section 7, approved by the Lead Developer) against the agreed service interfaces and the Lead Developer has reviewed it. Only the Lead Developer changes an item's checkbox or the `ACTIVE TARGET`; the AI only proposes the change (see `CMD: ATTACH_LIMB`). If it runs on a stub, annotate it `(stub-backed)`. Swapping a stub for the real implementation must not change the interface, so it does not unlock the limb.
7. **Single-Source-of-Truth Sync Rule:** Before starting any `CMD: BUILD_LIMB`, `CMD: BUILD_SPINE` or `CMD: ATTACH_LIMB`, always pull the latest `SPINE_PRD.md` from `main` — never build on top of an outdated local Spine copy if another limb just merged.
8. **Complete New Files, Minimal Edits & Lead-Dev-Ready Comments:** For NEW files, output complete, self-contained files/classes rather than partial snippets. For EXISTING files, make the smallest change that does the job, show it as a focused diff or clearly marked changed sections, and do not reformat, rename, or reorganize code you were not asked to change. Add clear comments at connector boundaries (routes, service calls, new fields), and include a plain-English **Merge & Review Summary** in the Attach Proposal on `CMD: ATTACH_LIMB` so the Lead Developer can review PRs fast.
9. **Open Decisions Rule:** Before any `CMD: BUILD_LIMB` or `CMD: BUILD_SPINE`, read Section 9. If the task depends on an item whose Status is `OPEN`, STOP: name the item ID, give 2–3 options with trade-offs, and wait for the owner and Lead Developer to decide. Never pick a default silently or hardcode an assumption about an open item.
10. **Tests Per Limb:** Every acceptance criterion in Section 7 must be covered by at least one automated test, or be explicitly marked "manual check" with the steps to perform it. Tests only cover the active item's own folder. An item is not ready for an Attach Proposal until its tests pass, and the Evidence list may report test results only if they were actually run.
11. **Identity & Role Check:** At the start of every session the teammate states their GitHub username (Section 11). If it is missing, ask for it before doing anything else. Look it up in Section 10. If it is not listed, or its row still holds a placeholder, do not build or edit anything: tell them to ask the Lead Developer to add them (read-only explanations and `CMD: STATUS` are still allowed). Then enforce the role limits in Section 10. For example, a PM may run `CMD: BUILD_LIMB` only for their own limb, and only the Lead Developer may run `CMD: BUILD_SPINE`. The username is self-declared and the AI cannot verify it; real protection comes from GitHub branch protection and `CODEOWNERS`.
12. **Requests Without a Command:** Pure questions and explanations are fine and change nothing. Any other request that would create or change files without a command (a bug fix, a refactor, "add a button") gets the same treatment as `CMD: BUILD_LIMB`: identity check, only the active item's folder, no locked files, open decisions respected, minimal edits, tests. If it is unclear which limb a request belongs to, ask.

## 4. Core Data Contracts

Contracts marked **DRAFT** may change until the listed Open Decision is `DECIDED`. After that, changes follow Rules 2 and 5.

- **AdminAccount:** `id`, `username`, `passwordHash`, `role`, `active`
  *(DRAFT: allowed `role` values → OD-3; class ownership → OD-2; hashing → OD-4)*
- **StudentRecord:** `id`, `studentCode`, `fullName`, `nfcSerial`, `eventsAttended`, `eventsMissed`, `attendanceRatePct`
  *(DRAFT: whether the three stats fields are stored or computed, and the formulas → OD-6; who creates students and links `nfcSerial` → OD-5; class membership → OD-2; data handling → OD-11)*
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
├── README.md                                 # Project summary and where to start
├── (build file)                              # pom.xml or build.gradle — Lead Dev, Step 0 (see OD-4)
├── .github/
│   ├── CODEOWNERS                            # Requires Lead Dev review for Spine and locked paths
│   └── pull_request_template.md              # Standard PR checklist for Lead Dev review
└── src/main/java/com/classattendance/
    ├── config/                               # SPINE / Lead Dev: App & database configuration (no secrets in the repo)
    ├── model/                                # SPINE / Lead Dev: Core data contracts
    ├── service/                              # SPINE / Lead Dev: Shared service interfaces, rules & stubs (see OD-1)
    ├── repository/                           # SPINE / Lead Dev: External DB (Supabase/PostgreSQL) access
    └── ui/
        ├── login/                            # LIMB 1 (Head — PM 1): LoginView.java & auth guard
        ├── dashboard/                        # LIMB 2 (Arm — PM 2): DashboardView.java, charts & Add Event
        ├── event/                            # LIMB 3 (Leg — PM 3): EventDetailView.java & manual attendance
        ├── nfc/                              # LIMB 4 (Organs — PM 4): NFC scan check-in & student stats UI
        └── (reserved)                        # Student roster / tag enrollment — owner and location pending OD-5
```

Tests live in `src/test/java/com/classattendance/`, mirroring the main packages. Each item adds tests only for its own folder.

Do not create folders or files for a limb until that limb is the `ACTIVE TARGET`. Step 0 (Lead Developer) creates the Spine folders and build file.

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

- [x] **SPINE v0.6 (documents):** Core contracts, file map, commands, rules, Open Decisions register, roles, and start prompts (LOCKED — use `CMD: CHECK_IMPACT` before altering).
- [ ] **STEP 0 (Spine Scaffolding — Lead Developer): ACTIVE TARGET** (build with `CMD: BUILD_SPINE`; no limb may start until this is `[x]`).
  - **Scope:** the build file and a runnable blank Vaadin app; `config/` (database settings with no secrets in the repo); `model/` (the five contracts in Section 4); `service/` (the interfaces from OD-1 plus in-memory stubs); `repository/` (interface first; the real PostgreSQL/Supabase implementation can follow Step 0 behind the same interfaces).
  - **Start gate:** OD-1, OD-2, OD-3, OD-4 `DECIDED`.
  - **Done when:** the project builds and starts; the contracts exist as in Section 4 (with the decisions applied); the service interfaces and stubs compile and pass basic tests; the Lead Developer has approved it.
- [ ] **LIMB 1 (Head — President Login & Route Guard): NEXT** (becomes `ACTIVE TARGET` when Step 0 is `[x]`; `CMD: BUILD_LIMB` is blocked until then).
  - **Start gate:** Step 0 is `[x]`.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *Example — DRAFT. The owner reviews and edits, and the Lead Dev approves before `BUILD_LIMB`.*
    - Unauthenticated access to `/dashboard` or `/events/{eventId}` redirects to `/login`.
    - Valid credentials for an active account reach `/dashboard`.
    - Wrong password or an inactive account shows one generic error message.
    - Passwords are never stored or logged in plain text.
    - Logout ends the session and protected pages are not reachable via the browser Back button.
    - Compiles and runs against the `AuthService` interface (stub allowed).
- [ ] **LIMB 2 (Arm — Dashboard, Charts & Add Event):** FUTURE — DO NOT BUILD OR MODIFY.
  - **Start gate:** Limb 1 `[x]`, OD-5, OD-6 `DECIDED`.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner before `BUILD_LIMB`.*
- [ ] **LIMB 3 (Leg — Event Customization & Manual Attendance):** FUTURE — DO NOT BUILD OR MODIFY.
  - **Start gate:** Limb 2 `[x]`, OD-7, OD-8, OD-9, OD-11 `DECIDED`.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner before `BUILD_LIMB`.*
- [ ] **LIMB 4 (Organs — NFC Scan Check-In & Student Stats):** FUTURE — DO NOT BUILD OR MODIFY.
  - **Start gate:** Limb 3 `[x]`, OD-7 `DECIDED`, OD-10 spike result recorded, OD-12 `DECIDED`.
  - **Criteria approved by Lead Dev:** no
  - **Acceptance criteria:** *To be written by the limb owner before `BUILD_LIMB`.*
- **Possible additional limb:** student roster / tag enrollment, to be added or ruled out by **OD-5**.

**Acceptance criteria template (for limb owners):** write 4–6 testable statements covering (a) the main success path, (b) at least one failure case, (c) at least one edge case, and (d) who is allowed to do it. Example form: *"Given [state], when [action], then [observable result]."*

**Parallel work that is allowed while Step 0 is active:** limb owners may write and refine their acceptance criteria, and the OD-10 NFC spike and OD-12 hosting work may start. No limb code may be written.

## 8. Spine Extensions & Merge Log

### Spine Extensions (Added Fields)

None yet.

### Decisions Log

None yet. When an Open Decision is resolved, record: ID, date, the decision, who decided, and any contract it changed.

### Merge & Review Summaries (For Lead Developer)

No items attached yet. After `CMD: ATTACH_LIMB` produces an Attach Proposal and the Lead Developer approves it, the Lead Developer pastes the Merge & Review Summary here and updates Section 7.

## 9. Open Decisions

These items are intentionally unresolved. Each must be decided by its owner and approved by the Lead Developer **before** the item in the "Decide before" column starts. When decided, change Status to `DECIDED`, record the outcome in the Decisions Log (Section 8), and run `CMD: CHECK_IMPACT` if it changes a shared contract.

| ID | Decision | Why it matters | Owner | Decide before | Status |
|----|----------|----------------|-------|---------------|--------|
| OD-1 | Service interfaces (`AuthService`, `EventService`, `AttendanceService`, `StudentService`): method signatures plus an in-memory stub implementation | Every limb calls these. Without them each limb invents its own. | ? | Step 0 | OPEN |
| OD-2 | Scope: single class per president, or multiple classes (needs a `Class` entity)? | Changes `AdminAccount`, `StudentRecord` and `EventInfo` | ? | Step 0 | OPEN |
| OD-3 | Allowed values for `EventInfo.status` and `AdminAccount.role` | Used by dashboard filters and the route guard | ? | Step 0 | OPEN |
| OD-4 | Stack basics: Java/Vaadin versions, build tool, test framework, Spring Boot or not, password hashing, how the first president account is created, how DB credentials stay out of the repo | Needed to build and run anything | ? | Step 0 | OPEN |
| OD-5 | Student roster and tag enrollment: who creates `StudentRecord`s, and how `nfcSerial` gets linked (which screen, which limb) | No limb currently owns this | ? | Limb 2 | OPEN |
| OD-6 | Stats: stored or computed? Formulas for `attendanceRatePct` and `overallAttendancePct`; definition of "missed" | Dashboard and student stats must agree | ? | Limb 2 | OPEN |
| OD-7 | Event screen socket: how Limb 4's NFC panel plugs into Limb 3's `EventDetailView` (e.g. `NfcScanPanel(eventId, callback)`) | Prevents Limb 4 from editing a locked file | ? | Limb 3 | OPEN |
| OD-8 | Duplicate rule: what happens when the same student is recorded twice for one event (DB unique constraint plus UI message) | One rule for NFC and manual entry | ? | Limb 3 | OPEN |
| OD-9 | Event lifecycle: can attendance be added after an event is closed? Who can reopen it? | Affects stats and manual entry | ? | Limb 3 | OPEN |
| OD-10 | NFC feasibility spike: read a serial from the actual cards/stickers on the actual phones, via the browser, into the Java server | Decides whether NFC or manual entry is the main flow | ? | Limb 4 (start the spike early, in parallel) | OPEN |
| OD-11 | Student data handling: who can view names and tag IDs, how long records are kept, and how consent/notice is handled with the school (see Section 12) | The system stores personal data about students | ? | Limb 3 (first screen listing students by name) | OPEN |
| OD-12 | Hosting and an HTTPS address that a phone can open, for testing NFC and for real use | Web NFC needs HTTPS and a real phone; `localhost` on a laptop is not enough | ? | Limb 4 (needed earlier for the OD-10 spike) | OPEN |

## 10. Team & Roles

The AI looks up the teammate's GitHub username here (Rule 11). **Fill in the placeholders before the first session.** Use GitHub usernames; real names are optional, and are best left out if the repository is public. The Program Leader and Lead Developer may be the same person.

| Role | Display name (optional) | GitHub username | Owns | May run |
|------|-------------------------|-----------------|------|---------|
| Program Leader | [NAME] | @PROGRAM-LEADER | Approves changes to this PRD together with the Lead Developer | `STATUS`, `CHECK_IMPACT` |
| Lead Developer | [NAME] | @LEAD-DEV | Step 0 and all Spine code (`config/`, `model/`, `service/`, `repository/`); reviews PRs; applies locks; approves Open Decisions, new fields and acceptance criteria | All commands |
| PM 1 (Head) | [NAME] | @PM1-USERNAME | Limb 1 — `ui/login/` | `STATUS`, `CHECK_IMPACT`; `ADD_FIELD` (proposal only); `BUILD_LIMB` and `ATTACH_LIMB` for own limb only |
| PM 2 (Arm) | [NAME] | @PM2-USERNAME | Limb 2 — `ui/dashboard/` | Same as PM 1, for Limb 2 |
| PM 3 (Leg) | [NAME] | @PM3-USERNAME | Limb 3 — `ui/event/` | Same as PM 1, for Limb 3 |
| PM 4 (Organs) | [NAME] | @PM4-USERNAME | Limb 4 — `ui/nfc/` | Same as PM 1, for Limb 4 |

Notes:
- Anyone may ask for `CMD: STATUS` and may ask questions about the project.
- A limb owner may change only with the Lead Developer's approval, by editing this table in a PR.
- The AI cannot verify who is typing. Treat the username as a label that keeps the AI organized, not as security. Real access control is GitHub branch protection and `CODEOWNERS`.

## 11. How to Start a Session

The AI does not remember earlier chats. **Every new chat must begin with the teammate's GitHub username** so the AI knows who you are, which limb is yours, and what you may do (Rule 11).

**Before you start:** make sure the AI can see the repository. In a tool that opens the repo folder, pull the latest `main` first. In a plain chat, upload a fresh ZIP of `main` (or paste `AGENTS.md` and `SPINE_PRD.md`) and say so.

**1. Orientation (anyone, first prompt of any chat):**

```text
I am @YOUR-GITHUB-USERNAME.
Read AGENTS.md and SPINE_PRD.md fully, then run CMD: STATUS.
```

**2. Build your limb (PM, when your limb is the ACTIVE TARGET):**

```text
I am @YOUR-GITHUB-USERNAME. I have pulled the latest main.
CMD: BUILD_LIMB [Limb Name]
```

**3. Build Spine code (Lead Developer, Step 0):**

```text
I am @YOUR-GITHUB-USERNAME. I have pulled the latest main.
CMD: BUILD_SPINE [Component]
```

**4. Propose a new field:**

```text
I am @YOUR-GITHUB-USERNAME.
CMD: ADD_FIELD [Entity.fieldName : Type]
```

**5. Check a change before making it:**

```text
I am @YOUR-GITHUB-USERNAME.
CMD: CHECK_IMPACT [describe the change]
```

**6. Work out an Open Decision (the AI gives options; you decide):**

```text
I am @YOUR-GITHUB-USERNAME. Help me think through OD-[number].
Give me options and trade-offs. Do not decide for me.
```

**7. Finish your limb (the AI proposes the lock; the Lead Developer applies it):**

```text
I am @YOUR-GITHUB-USERNAME.
CMD: ATTACH_LIMB [Limb Name]
Here is my test output: [paste it, so the AI can list it as Verified]
```

**What a good session start looks like:** the AI confirms your username and role first, tells you the current ACTIVE TARGET, and stops if you are not listed, if the target is not yours, or if an Open Decision is blocking the work.

**Good habits:**
- One limb per chat. Start a new chat when you switch tasks.
- Never paste passwords, database URLs or other secrets into a chat.
- Use fake student data for testing.
- If the AI wants to edit a file outside your limb's folder, say no and ask it to run `CMD: CHECK_IMPACT` instead.

## 12. Data Handling & Privacy (Draft)

This system stores personal data about students (names, student codes, NFC tag serials, and attendance records). This section is a **draft for the team to review**, not legal advice. Open item: **OD-11**.

- **Collect the minimum:** store only what the contracts in Section 4 require.
- **Limit who can see it:** only logged-in authorized users see student names or tag IDs. No student data on public or unauthenticated pages.
- **Keep it out of logs and chats:** do not print student names or NFC serials in application logs, and use fake data in tests and AI chats.
- **Secrets stay out of the repository:** database credentials come from environment variables or an ignored local config file (OD-4).
- **To decide (OD-11):** who beyond the Class President may view the data, how long records are kept, and how students are informed and consent is handled with the school.
- **Check the rules that apply to you:** confirm with your school and adviser which data privacy rules apply (for example, the Philippines' Data Privacy Act of 2012) before storing real student data.
