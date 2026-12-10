# 03 — Product Backlog, Story Card & Acceptance Examples

## 1. Epics and Ordered Backlog
**Epics**
- **E1 – Gate Scheduling Core** (SRS 3.5, FR-02)
- **E2 – Gate Operations Visibility** (SRS 3.5, FR-08)
- **E3 – Engineering Foundations** (SRS §10–11: DoD, quality)

| Rank | ID | Epic | Item | SRS ref | Priority | Est. |
|---|---|---|---|---|---|---|
| 1 | US-02 | E1 | As **flight operations staff**, I want to **inspect whether a gate is available for a period without changing any assignment**, so that I can plan safely before committing. | FR-02 | Must | 3 |
| 2 | EN-01 | E3 | **Enabler:** repository check gate (`scripts/check.sh` + CI) and AAA test harness used by all stories. | DoD | Must | 2 |
| 3 | US-01 | E1 | As **flight operations staff**, I want to **assign a flight to a gate for a period**, so that departures have a gate. | FR-02 | Must | 5 |
| 4 | US-05 | E1 | As **flight operations staff**, I want **tier quotas and duration caps enforced** (Standard vs Priority), so that gates are shared fairly. | FR-02 | Should | 5 |
| 5 | US-03 | E1 | As **flight operations staff**, I want to **release an assignment**, so that the gate becomes free again. | FR-02 | Should | 3 |
| 6 | US-04 | E2 | As a **gate agent**, I want to **view flights assigned to my gate**, so that I can prepare for departures. | FR-08 | Must | 3 |

**Priority justification**
1. **US-02 first:** read-only, lowest risk; forces the key design decisions (`TimePeriod`, `[start,end)`, encapsulated schedule) that every other story reuses.
2. **EN-01 second:** the gate makes every later story verifiable; cheap and unblocks reviews.
3. **US-01** depends on US-02's conflict logic and adds state change.
4. **US-05** layers rules on US-01, and the rules (A-2) still need confirming.
5. **US-03** is only meaningful once assignments can be created.
6. **US-04** is a Must for operations but needs stored assignments; it is a read-only view and follows once US-01 exists.

**Sprint 1 MVP scope:** US-02 is the first thin slice. The MVP then adds US-01 (assign) and US-05 (tier rules), which Milestone 2 designs and specifies with SOLID and AAA tests. US-03 and US-04 go to Sprint 2.

## 2. INVEST Check (top stories)
| Criterion | US-02 | US-01 |
|---|---|---|
| **I**ndependent | ✔ Needs only an in-memory schedule | ◐ Reuses US-02 conflict rule (explicit dependency) |
| **N**egotiable | ✔ Result names and message wording are open | ✔ Buffer (A-3) is open |
| **V**aluable | ✔ Staff avoid planning on a taken gate | ✔ Gate actually reserved |
| **E**stimable | ✔ Small, well-understood rules | ✔ |
| **S**mall | ✔ Fits in a sprint (3 pts) | ✔ (5 pts) |
| **T**estable | ✔ AQ-01..AQ-05 | ✔ Conflict/adjacent/invalid cases |

## 3. Story Card (Template C.2) — US-02
| Field | Content |
|---|---|
| **Story ID / Title** | US-02 — Inspect Gate Availability Without Creating or Modifying Assignments |
| **Actor & Value** | *Flight Operations Staff* can see whether a gate is free for a time window, so they can choose a feasible gate before committing to an assignment. |
| **In scope** | Query by `(gateId, TimePeriod)`; outcomes `AVAILABLE`, `UNAVAILABLE`, `INVALID_PERIOD`; `TimePeriod` value object with `[start, end)` overlap; unmodifiable read access to a gate's assignments. |
| **Out of scope** | Creating/releasing assignments, quotas, duration caps, tiers, buffer, persistence, authentication, UI beyond the View C wireframe. |
| **Confirmed rules** | (R1) Periods are half-open `[start, end)`. (R2) Overlap only matters on the **same gate**. (R3) An enquiry never changes state. (R4) `start >= end` is an invalid period with its own identifiable outcome. |
| **Temporary assumptions** | A-4 (local time, minute precision), A-5 (gate ID is a non-blank string), A-3 (zero buffer). |
| **Relative estimate** | **3 story points** (smallest meaningful slice; reference story = 3). |
| **Dependencies** | None. EN-01 recommended. |
| **Done when** | AQ-01..AQ-05 pass; DoD satisfied (see doc 05). |

## 4. Acceptance Examples (Template C.3)
**Fixture for all examples:** date `2026-12-14`. Gate `G-A1` has one assignment: `FL-101`, `[10:00, 11:00)`. Gates `G-A2` and `G-B2` have none.

### AQ-01 — Empty schedule
- **Given** gate `G-B2` has no assignments
- **When** staff ask availability for `G-B2`, `[09:00, 10:00)`
- **Then** the result is **AVAILABLE**
- **State afterwards:** unchanged — `G-B2` still has 0 assignments.

### AQ-02 — Overlapping interval
- **Given** `G-A1` holds `FL-101` `[10:00, 11:00)`
- **When** staff ask availability for `G-A1`, `[10:30, 11:30)`
- **Then** the result is **UNAVAILABLE**
- **State afterwards:** unchanged — `G-A1` still holds only `FL-101` `[10:00, 11:00)`.

### AQ-03 — Adjacent boundary `[start, end)`
- **Given** `G-A1` holds `FL-101` `[10:00, 11:00)`
- **When** staff ask availability for `G-A1`, `[11:00, 12:00)` *(and separately `[09:00, 10:00)`)*
- **Then** both results are **AVAILABLE** (the end of one equals the start of the other: no overlap)
- **State afterwards:** unchanged — still only `FL-101`.

### AQ-04 — Different gate, same time
- **Given** `G-A1` holds `FL-101` `[10:00, 11:00)` and `G-A2` is empty
- **When** staff ask availability for `G-A2`, `[10:00, 11:00)`
- **Then** the result is **AVAILABLE**
- **State afterwards:** unchanged — `G-A1` has 1 assignment, `G-A2` has 0.

### AQ-05 — Equal or reversed start/end
- **Given** any schedule (here `G-A1` holds `FL-101`)
- **When** staff ask availability for `G-A1` with (a) `[10:00, 10:00)` or (b) `[11:00, 10:00)`
- **Then** both return **INVALID_PERIOD** (not AVAILABLE, not UNAVAILABLE, no raw exception shown to the user)
- **State afterwards:** unchanged — `G-A1` still holds only `FL-101`.

| Example | Boundary / risk covered |
|---|---|
| AQ-01 | Empty state, no false conflicts |
| AQ-02 | Partial overlap detected |
| AQ-03 | Off-by-one at `end == start` |
| AQ-04 | Conflict scoped per gate |
| AQ-05 | INV-1 surfaces as an identifiable outcome |
