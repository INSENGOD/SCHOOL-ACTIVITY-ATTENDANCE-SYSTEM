# AGENTS.md — Repository AI Operating Guide

Before reading, creating, or modifying any file in this repository, follow these rules strictly.

`SPINE_PRD.md` is the single source of truth. This file is the startup checklist and the hard stops. Command definitions, the Cross-Limb Impact Warning format, and the full collaboration rules live in `SPINE_PRD.md` (Sections 2 and 3) and are not repeated here. If this file and `SPINE_PRD.md` ever disagree, `SPINE_PRD.md` wins, and you should tell the teammate about the mismatch.

## 1. Startup Checklist (every session)

1. Read `SPINE_PRD.md` in full.
2. Assume the teammate has pulled the latest `main`. If you cannot tell, ask them to confirm before building. Never build against stale assumptions.
3. Inspect existing classes under `src/main/java/com/classattendance/` (especially `model/`, `service/`, `repository/`, `config/`, and any `[x]` locked files) before writing new code.
4. Read Section 9 (Open Decisions) and the Decisions Log in Section 8.
5. Identify the single limb marked `ACTIVE TARGET` in Section 7 and check its start gate and acceptance criteria.

Never invent field, route, entity, service, or method names that contradict `SPINE_PRD.md`. Avoid duplicate models, duplicate routes, and stray helper classes.

## 2. Hard Stops

Stop and report to the teammate instead of continuing when:

- **The task depends on an `OPEN` Open Decision.** Name the item ID (for example, OD-7), give 2–3 options with trade-offs, and wait for the owner and Lead Developer to decide. Never pick a default silently, and never hardcode an assumption about an open item into any file.
- **The limb's start gate is not met** (the required ODs are not `DECIDED`), or its acceptance criteria are still blank.
- **The change touches a `[x]` LOCKED limb, a shared field, a route, or a connector.** Issue a Cross-Limb Impact Warning (format in `SPINE_PRD.md`, Section 3, Rule 5) and get Lead Developer approval first.
- **The request is for a `FUTURE` limb.** Do not write code, routes, UI views, or database logic for unchecked `[ ]` limbs below the active target.
- **A needed shared model or service method does not exist.** Propose the interface addition and run `CMD: CHECK_IMPACT`. Do not create ad-hoc helpers inside UI views.

## 3. File Ownership & Boundaries

Place new files only in their designated package from `SPINE_PRD.md` Section 5:

- `config/` — Spine / Lead Developer: App & database configuration
- `model/` — Spine / Lead Developer: Core data contracts (`AdminAccount`, `StudentRecord`, `EventInfo`, `AttendanceEntry`, `DashboardSummary`)
- `service/` — Spine / Lead Developer: Shared service interfaces & business rules
- `repository/` — Spine / Lead Developer: External SQL database (PostgreSQL / Supabase) access
- `ui/login/` — LIMB 1 (Head): Login view & route/auth guard
- `ui/dashboard/` — LIMB 2 (Arm): Dashboard view, charts & Add Event flow
- `ui/event/` — LIMB 3 (Leg): Event customization & manual attendance entry
- `ui/nfc/` — LIMB 4 (Organs): NFC scan check-in & student attendance stats UI
- Student roster / tag enrollment: reserved, owner and location pending OD-5. Do not create files for it until it is decided.

Only change files inside the active limb's package. Do not modify another limb's files, including to make your own code compile.

## 4. Mock / Stub Support

Where the external database or a downstream service is not yet wired, compile cleanly against the shared interfaces and stubs defined by the Spine (see OD-1) rather than hardcoding parallel schemas or inventing a second data layer. A limb that runs on a stub is annotated `(stub-backed)` when attached.

## 5. Commands & Required Outputs

The commands are `CMD: BUILD_LIMB`, `CMD: ADD_FIELD`, `CMD: CHECK_IMPACT`, and `CMD: ATTACH_LIMB`. Their full definitions are in `SPINE_PRD.md`, Section 2. In every case:

- **`CMD: BUILD_LIMB`:** Build only the `ACTIVE TARGET` limb, in its designated folder, using exact Spine contracts. Output complete, self-contained files (no truncated snippets) with clear comments at connector boundaries (routes, service calls, added fields). Run the startup checklist and hard stops first.
- **`CMD: ADD_FIELD`:** Prefer additive fields with safe defaults or nullable behavior so existing limbs keep compiling. Evaluate cross-limb impact and provide the exact entry for `SPINE_PRD.md` Section 8 (Spine Extensions).
- **`CMD: CHECK_IMPACT`:** Output the structured Cross-Limb Impact Warning before any shared or locked change.
- **`CMD: ATTACH_LIMB`:** Update `SPINE_PRD.md` in the current branch: mark the completed limb `[x] (**LOCKED**)`, promote the next unchecked limb to `**ACTIVE TARGET**`, and append a **Lead Developer Merge & Review Summary** to Section 8. The summary lists files added/changed, connectors used, fields added, cross-limb impacts, tested checks, whether the limb is stub-backed or wired to the real database, and which Open Decisions it relied on.

## 6. Open Decisions

- Section 9 of `SPINE_PRD.md` lists decisions that are deliberately unresolved. Each has an owner and a "Decide before" limb.
- When a decision is made, it is recorded in the Decisions Log (Section 8) and its Status becomes `DECIDED`. Follow the recorded outcome from then on.
- If a decided item changes a shared contract, run `CMD: CHECK_IMPACT` before editing.
- If you notice a decision that nobody has listed (a gap the Spine does not cover), do not guess. Tell the teammate, and propose a new OD entry with a suggested owner and "Decide before" limb.

## 7. Working Style

- Explain what you are about to change and why in plain language before writing large amounts of code. Teammates are learning, so favor clarity over cleverness.
- When a teammate asks for a design choice that belongs to them (for example, which fields a screen needs), offer options and trade-offs instead of silently deciding.
- Keep comments in code short and useful, focused on connector boundaries and non-obvious rules.
- Never commit secrets (database URLs, passwords, API keys). Configuration values come from environment variables or an ignored local config file (see OD-4).
