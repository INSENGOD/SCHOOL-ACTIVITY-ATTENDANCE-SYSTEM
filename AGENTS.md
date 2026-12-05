# AGENTS.md — Repository AI Operating Guide

Before reading, creating, or modifying any file in this repository, follow these rules strictly.

## 1. Source of Truth & Sync
- Always read `SPINE_PRD.md` in full before proposing or writing code.
- Assume the teammate has pulled the latest `main` branch. Never build against stale assumptions or invent field, route, entity, or method names that contradict `SPINE_PRD.md`.
- Inspect existing classes under `src/main/java/com/classattendance/` (especially `model/`, `service/`, `repository/`, `config/`, and any `[x]` locked files) before writing new code. Avoid duplicate models, duplicate routes, or stray helper classes.

## 2. Checklist & State Lock Enforcement
- **Frozen (`[x]` LOCKED):** Never modify, refactor, or rewrite files belonging to a limb marked `[x]` unless an approved connector or field change explicitly requires it—and only after issuing a **Cross-Limb Impact Warning** and getting Lead Developer approval.
- **Active Target Only:** Only implement the single limb currently marked `**ACTIVE TARGET**` in `SPINE_PRD.md`.
- **No Skipping Ahead:** Never write code, routes, UI views, or database logic for unchecked `[ ]` limbs marked `FUTURE` below the active target.
- **Mock / Stub Support:** Where the external database or downstream service is not yet wired, compile cleanly against shared interfaces/stubs defined by the Spine rather than hardcoding parallel schemas.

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

## 4. Commands & Required Outputs
- **`CMD: BUILD_LIMB [Limb Name]`:** Build only the assigned `ACTIVE TARGET` limb in its designated folder using exact Spine contracts. Output complete, self-contained files (no truncated snippets) with clear comments at connector boundaries (routes, service calls, added fields).
- **`CMD: ADD_FIELD [Entity.fieldName : Type]`:** Propose an additive field (preferring safe defaults or nullable behavior so existing limbs keep compiling), evaluate cross-limb impact, and provide the exact entry for `SPINE_PRD.md` Section 8 (`Spine Extensions`).
- **`CMD: CHECK_IMPACT [Proposed Change]`:** Stop before changing shared contracts, routes, or `[x]` locked limbs and output a structured **Cross-Limb Impact Warning**:
  1. **What is changing:** Exact field, route, or connector name.
  2. **Affected limbs & owners:** Impacted limbs, roles, and files.
  3. **Why it must be altered:** Full technical and flow reason.
  4. **Risk if uncoordinated:** What breaks or drifts if merged without updating affected limbs.
  5. **Safe rollout path:** Additive/backward-compatible steps and Lead Developer / Program Leader sign-off needed.
- **`CMD: ATTACH_LIMB [Limb Name]`:** Update `SPINE_PRD.md` in the current branch so the completed limb becomes `[x] (**LOCKED**)`, the next unchecked limb becomes `**ACTIVE TARGET**`, and a clear **Lead Developer Merge & Review Summary** (files added/changed, connectors used, fields added, cross-limb impacts, and tested checks) is appended to Section 8.
