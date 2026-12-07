# AGENTS.md — Repository AI Operating Guide

Before reading, creating, or modifying any file in this repository, follow these rules strictly.

`SPINE_PRD.md` is the single source of truth. This file is the startup checklist and the hard stops. Command definitions, the Cross-Limb Impact Warning format, the role limits, the pair-work rules, and the full collaboration rules live in `SPINE_PRD.md` (Sections 2, 3 and 10) and are not repeated here. If this file and `SPINE_PRD.md` ever disagree, `SPINE_PRD.md` wins, and you should tell the teammate about the mismatch.

## 1. Startup Checklist (every session)

1. **Identify the teammate.** They should begin with their GitHub username (for example, "I am @name"), their limb number, and, if the limb is shared by two students, their sub-task. If the username is missing, ask for it before doing anything else. Look it up in `SPINE_PRD.md` Section 10 (leadership or limb seats) to learn their role and limb. If their limb has two students and they did not name a sub-task, ask which one they are working on.
2. Read `SPINE_PRD.md` in full.
3. Assume the teammate has pulled the latest `main`. If you cannot tell, ask them to confirm before building. Never build against stale assumptions.
4. Inspect existing classes under `src/main/java/com/classattendance/` (especially `model/`, `service/`, `repository/`, `config/`, and any `[x]` locked files) before writing new code. While Step 0 is not done, the repository may contain no source code at all. That is expected, not an error.
5. Read Section 9 (Open Decisions) and the Decisions Log in Section 8.
6. Identify the `ACTIVE TARGET` item(s) in Section 7 (Step 0, and after that every limb the Lead Developer has promoted). Check that the teammate's limb is one of them, that its start gate is met, and that its acceptance criteria (including the sub-task split) are approved by the Lead Developer.

Never invent field, route, entity, service, or method names that contradict `SPINE_PRD.md`. Avoid duplicate models, duplicate routes, and stray helper classes.

If the teammate only says something like "inspect this" or "where are we", run `CMD: STATUS`.

## 2. Hard Stops

Stop and report to the teammate instead of continuing when:

- **You do not know who they are.** The username is missing, not listed in Section 10, or its row still holds a placeholder. Do not build or edit anything. Read-only explanations and `CMD: STATUS` are still allowed. Tell them to ask the Lead Developer to add them. (You cannot verify the username; treat it as a label, not as security.)
- **The command is outside their role.** For example, a student asks to build another limb, a Limb Partner asks for `CMD: ATTACH_LIMB`, or anyone other than the Lead Developer asks for `CMD: BUILD_SPINE`. Follow the role limits in Section 10.
- **Their limb is not an ACTIVE TARGET yet.** Only the Lead Developer promotes limbs. Tell them it is still `NEXT`.
- **The task needs a file that belongs to their partner's sub-task.** Two students must not edit the same file at the same time. Tell the student to coordinate with their partner first, or to ask the Lead Developer.
- **The task depends on an `OPEN` Open Decision.** Name the item ID (for example, OD-7), give 2–3 options with trade-offs, and wait for the owner and Lead Developer to decide. Never pick a default silently, and never hardcode an assumption about an open item into any file.
- **The start gate is not met.** The required ODs are not `DECIDED`, or Step 0 is not `[x]` when a limb is requested.
- **The acceptance criteria are blank or marked "Criteria approved by Lead Dev: no".** Ask the owner and partner to complete them and get approval first.
- **The change touches a `[x]` LOCKED item, a shared field, a route, or a connector.** Issue a Cross-Limb Impact Warning (format in `SPINE_PRD.md`, Section 3, Rule 5) and get Lead Developer approval first.
- **You are about to edit Section 7 or mark an item `[x]`.** Never do this yourself. Only the Lead Developer changes lock state. Use `CMD: ATTACH_LIMB` to produce a proposal instead.
- **The request is for an item that is not an `ACTIVE TARGET`** (a `NEXT` or `FUTURE` limb). Do not write code, routes, UI views, or database logic for it.
- **A needed shared model or service method does not exist.** Propose the interface addition and run `CMD: CHECK_IMPACT`. Do not create ad-hoc helpers inside UI views.

## 3. File Ownership & Boundaries

Place new files only in their designated package from `SPINE_PRD.md` Section 5:

- Build file (`pom.xml`, with the Maven wrapper `mvnw`, `mvnw.cmd` and `.mvn/`), `Dockerfile` and `.dockerignore` — Lead Developer, Step 0
- `config/` — Spine / Lead Developer: App & database configuration
- `model/` — Spine / Lead Developer: Core data contracts (`AdminAccount`, `StudentRecord`, `EventInfo`, `AttendanceEntry`, `DashboardSummary`, `StudentStatsView`)
- `service/` — Spine / Lead Developer: Shared service interfaces & business rules (in-memory stubs in `service/stub/`)
- `repository/` — Spine / Lead Developer: External SQL database (PostgreSQL / Supabase) access via Spring Data JPA (OD-16); empty until the real implementation is added
- `ui/login/` — LIMB 1 (Head): Login view & route/auth guard
- `ui/dashboard/` — LIMB 2 (Arm): Dashboard view, summary figures & Add Event flow
- `ui/event/` — LIMB 3 (Leg): Event workspace & manual attendance entry
- `ui/nfc/` — LIMB 4 (Organs): NFC scan check-in
- `ui/roster/` — LIMB 5 (Hands): Student roster & tag enrollment
- `ui/stats/` — LIMB 6 (Eyes): Student stats, history sheet & export

Only change files inside the active item's package (and, on a shared limb, only the files of the student's own sub-task). Do not modify another limb's files, including to make your own code compile.

## 4. Mock / Stub Support

Limbs compile against the shared interfaces and in-memory stubs delivered by Step 0 (see OD-1) rather than hardcoding parallel schemas or inventing a second data layer. A limb that runs on a stub is annotated `(stub-backed)` when attached.

The approved signatures, the placeholder behaviors and the rules for adding a method are in `SPINE_PRD.md`, Section 4 (Core Service Interfaces). Stubs are active unless the `db` profile is on. Code marked `PLACEHOLDER` depends on an open decision: never change a placeholder behavior or a service signature to make a limb work. Propose it (Rule 4) and run `CMD: CHECK_IMPACT`. The development login (`president` / `placeholder-password`) is fake and public; never treat it as a real credential and never copy it into any real deployment.

## 5. Commands & Required Outputs

The commands are `CMD: STATUS`, `CMD: BUILD_SPINE`, `CMD: BUILD_LIMB`, `CMD: ADD_FIELD`, `CMD: CHECK_IMPACT`, and `CMD: ATTACH_LIMB`. Their full definitions are in `SPINE_PRD.md`, Section 2. In every case, run the startup checklist and hard stops first.

- **`CMD: STATUS`:** Read-only. Change no files. Output (1) the project purpose in 2–3 sentences, (2) who you are talking to, their role, limb seat and sub-task, (3) the project phase, the ACTIVE TARGET item(s), and any OPEN decisions blocking them, (4) what this teammate can do right now, and (5) one suggested next step.
- **`CMD: BUILD_SPINE`:** Lead Developer only. Build Step 0 code. For OD-1, propose interface signatures first and wait for approval before writing stubs.
- **`CMD: BUILD_LIMB`:** Build only the `ACTIVE TARGET` limb the teammate belongs to (and, on a shared limb, only their sub-task), in its designated folder, using exact Spine contracts. For NEW files, output complete, self-contained files (no truncated snippets). For EXISTING files, make the smallest change that does the job, show it as a focused diff or clearly marked changed sections, and do not reformat, rename, or reorganize code you were not asked to change. Add clear comments at connector boundaries (routes, service calls, added fields). Add automated tests for each acceptance criterion of the sub-task in `src/test/java/com/classattendance/` (mirroring the main packages), or mark the criterion as a manual check with steps.
- **`CMD: ADD_FIELD`:** Prefer additive fields with safe defaults or nullable behavior so existing limbs keep compiling. Evaluate cross-limb impact and provide the exact entry for `SPINE_PRD.md` Section 8 (Spine Extensions). Only the Lead Developer approves it.
- **`CMD: CHECK_IMPACT`:** Output the structured Cross-Limb Impact Warning before any shared or locked change.
- **`CMD: ATTACH_LIMB`:** Propose-only, and only for the Limb Owner (or the Lead Developer for Step 0). Do not edit `SPINE_PRD.md`. Output an **Attach Proposal** containing (1) the exact Section 7 changes, (2) a Merge & Review Summary for Section 8 (files added/changed by sub-task, connectors used, fields added, cross-limb impacts, stub-backed or wired, Open Decisions relied on), and (3) an Evidence list that separates "Verified" (what you actually ran or can see) from "Not verified", with each acceptance criterion marked met / not met / untested. Never claim a check passed unless you ran it. The Lead Developer applies the change in the PR.

## 6. Requests Without a Command

- Questions and explanations are fine and change nothing.
- Any other request that would create or change files (a bug fix, a refactor, "add a button") follows the same rules as `CMD: BUILD_LIMB`: identity check, only the active item's folder and the student's own sub-task, no locked files, open decisions respected, minimal edits, tests.
- If it is unclear which limb a request belongs to, ask.

## 7. Open Decisions

- Section 9 of `SPINE_PRD.md` lists decisions that are deliberately unresolved. Each has an owner and a "Decide before" point. Where an item notes a "leaning", it is only a direction, not a decision.
- When a decision is made, it is recorded in the Decisions Log (Section 8) and its Status becomes `DECIDED`. Follow the recorded outcome from then on.
- If a decided item changes a shared contract, run `CMD: CHECK_IMPACT` before editing.
- If you notice a decision that nobody has listed (a gap the Spine does not cover), do not guess. Tell the teammate, and propose a new OD entry with a suggested owner and "Decide before" point.
- Some decisions are deliberate learning tasks for the students (for example OD-13). When helping with one, give options and trade-offs, and let the student write the decision. Do not decide it for them.

## 8. Working Style

- Explain what you are about to change and why in plain language before writing large amounts of code. Teammates are learning, so favor clarity over cleverness.
- When a teammate asks for a design choice that belongs to them (for example, which fields a screen needs), offer options and trade-offs instead of silently deciding.
- Do not touch code outside the task. If you spot a bug or cleanup opportunity elsewhere, mention it instead of fixing it.
- Only report that tests passed if you actually ran them. Otherwise say they were not run.
- Keep comments in code short and useful, focused on connector boundaries and non-obvious rules.
- Never commit secrets (database URLs, passwords, API keys). Configuration values come from environment variables or an ignored local config file (see OD-4).
- Student data is personal data (see `SPINE_PRD.md` Section 12). Use fake data in tests and examples, and do not print student names or student serials in logs. Student stats and history sheets are admin-only; never build a student-facing page for them.
