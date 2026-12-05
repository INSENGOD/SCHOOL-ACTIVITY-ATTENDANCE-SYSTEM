# SPINE PRD — NFC Class Attendance System (v0.4)

## 1. System Overview & Stack
- **Purpose:** Class attendance web application where the Class President logs in, views a dashboard with attendance charts and an "Add Event" action, customizes event info, and records student attendance via NFC tap or manual entry while updating student attendance stats and dashboard metrics in an external database.
- **Tech Stack:**
  - **UI & Web Layer:** Java + Vaadin Flow (plus browser NFC scan bridge for Android/HTTPS where supported)
  - **Backend & Data Layer:** Java service/repository layer + External SQL Database (PostgreSQL / Supabase)
  - **Hardware (linked later):** NFC cards/stickers + NFC-capable Android phone
- **Repository Mode:** This `SPINE_PRD.md` lives inside the Git repository. AI MUST inspect the actual repository files and `SPINE_PRD.md` before proposing or writing code.

## 2. AI Commands
Teammates invoke these commands when working with AI in the repository:
- `CMD: BUILD_LIMB [Limb Name]` — Inspect the repo, then build ONLY the assigned `ACTIVE TARGET` limb inside its designated file path using current Spine contracts.
- `CMD: ADD_FIELD [Entity.fieldName : Type]` — Propose an additive field (with safe default/nullable behavior), check cross-limb effects, and prepare the Spine Extensions Log entry.
- `CMD: CHECK_IMPACT [Proposed Change]` — Analyze how a field, route, or connector change affects `[x]` locked limbs or shared contracts before modifying shared code.
- `CMD: ATTACH_LIMB [Limb Name]` — Automatically update `SPINE_PRD.md` in the branch: mark the completed limb `[x] (**LOCKED**)`, promote the next `[ ]` limb to `**ACTIVE TARGET**`, and append a **Lead Developer Merge & Review Summary**.

## 3. Strict AI & Collaboration Rules
1. **Repo-First Verification:** Always read `SPINE_PRD.md` and inspect existing classes in `model/` and `service/` before writing code. Never guess signatures or create duplicate models/helpers.
2. **Frozen Checked Limbs (`[x]`):** Any limb marked `[x]` is **LOCKED**. Do NOT modify, refactor, or rewrite files belonging to a `[x]` limb unless a connector or shared field change explicitly requires it—and only after issuing a **Cross-Limb Impact Warning** and receiving Lead Developer approval.
3. **Active Target Only (No Skipping Down the Checklist):** Work ONLY on the single limb marked **ACTIVE TARGET**. Do NOT generate code, routes, or database logic for `FUTURE` unchecked `[ ]` limbs below it on the checklist.
4. **File Ownership & Boundary Rule:** Create new files only inside the assigned limb's designated path/package (see Section 5). If a limb needs a shared model/service method that does not exist yet, propose the interface addition and run `CMD: CHECK_IMPACT` instead of inventing ad-hoc helper classes inside UI views.
5. **Cross-Limb Impact Warning (Mandatory Before Shared/Locked Edits):** Whenever a requested change alters a shared field, route, connector, or `[x]` limb, **stop and output a structured warning** containing:
   - **What is changing:** Exact field, route, or connector name.
   - **Affected limbs & owners:** Which limbs/roles and files are impacted.
   - **Why it must be altered:** Full technical/flow reason for the change.
   - **Risk if uncoordinated:** What breaks or goes out of sync if merged without updating the affected limb.
   - **Safe rollout path:** Safe migration steps (e.g., additive nullable/default field first, Lead Dev & Program Leader sign-off).
6. **Mock/Stub Until Backend Is Ready Rule:** Since the Lead Developer owns the external database/repository layer while PMs build UI limbs, limbs may compile against a clean interface/stub first, and should be marked `[x]` only when wired cleanly to the agreed contract and reviewed by the Lead Developer.
7. **Single-Source-of-Truth Sync Rule:** Before starting any `CMD: BUILD_LIMB` or `CMD: ATTACH_LIMB`, always pull the latest `SPINE_PRD.md` from `main`—never build on top of an outdated local Spine copy if another limb just merged.
8. **Complete Code & Lead-Dev-Ready Comments:** Output complete, self-contained files/classes rather than partial snippets. Add clear comments at connector boundaries (routes, service calls, new fields), and generate a plain-English **Merge & Review Summary** on `CMD: ATTACH_LIMB` so the Lead Developer can review PRs fast.

## 4. Core Data Contracts
- **AdminAccount:** `id`, `username`, `passwordHash`, `role`, `active`
- **StudentRecord:** `id`, `studentCode`, `fullName`, `nfcSerial`, `eventsAttended`, `eventsMissed`, `attendanceRatePct`
- **EventInfo:** `id`, `name`, `eventDate`, `eventTime`, `description`, `status`
- **AttendanceEntry:** `id`, `eventId`, `studentId`, `recordedAt`, `method` (`NFC` | `MANUAL`)
- **DashboardSummary:** `totalEventsCreated`, `totalStudents`, `overallAttendancePct`

*(Note: NFC tag serial linking details will be expanded cleanly in a later step without breaking existing core fields.)*

## 5. Repository File Structure & Ownership Map
```text
nfc-attendance-system/
├── SPINE_PRD.md                              # Program Leader & Lead Dev (updated on every attach)
├── AGENTS.md                                 # Repo-wide AI instruction pointer
├── .github/
│   └── pull_request_template.md              # Standard PR checklist for Lead Dev review
└── src/main/java/com/classattendance/
    ├── config/                               # SPINE / Lead Dev: App & database configuration
    ├── model/                                # SPINE / Lead Dev: Core data contracts
    ├── service/                              # SPINE / Lead Dev: Shared service interfaces & rules
    ├── repository/                           # SPINE / Lead Dev: External DB (Supabase/PostgreSQL) access
    └── ui/
        ├── login/                            # LIMB 1 (Head — PM 1): LoginView.java & auth guard
        ├── dashboard/                        # LIMB 2 (Arm — PM 2): DashboardView.java, charts & Add Event
        ├── event/                            # LIMB 3 (Leg — PM 3): EventDetailView.java & manual attendance
        └── nfc/                              # LIMB 4 (Organs — PM 4): NFC scan check-in & student stats UI

##6. Routes & Limb Sockets

    /login -> President Login (username, password)

    /dashboard -> Admin Dashboard (DashboardSummary, charts, Add Event, event list)

    /events/{eventId} -> Event Workspace (customize EventInfo, NFC scan check-in, MANUAL attendance add, event attendance list)

##7. Limb Checklist & State Lock

    [x] SPINE v0.4: Core contracts, file map, commands, and rules (LOCKED — use CMD: CHECK_IMPACT before altering).

    [ ] LIMB 1 (Head — President Login & Route Guard): ACTIVE TARGET (build only this limb now).

    [ ] LIMB 2 (Arm — Dashboard, Charts & Add Event): FUTURE — DO NOT BUILD OR MODIFY.

    [ ] LIMB 3 (Leg — Event Customization & Manual Attendance): FUTURE — DO NOT BUILD OR MODIFY.

    [ ] LIMB 4 (Organs — NFC Scan Check-In & Student Stats): FUTURE — DO NOT BUILD OR MODIFY.

##    8. Spine Extensions & Merge Log
Spine Extensions (Added Fields)

    None yet.

Merge & Review Summaries (For Lead Developer)

    No limbs attached yet. When CMD: ATTACH_LIMB runs, append the Merge & Review Summary here and update Section 7.
