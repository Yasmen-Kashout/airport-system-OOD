# 03 — Simulated TDD & Arrange–Act–Assert Test Suite Specification

**Milestone 2 · Sprint 1 · Owner:** Sana Rizgar (Test & Acceptance Lead) · **Depends on:** docs 01 and 02

This document specifies the tests. No test code is included in this milestone. Each row can be turned into one automated test later without changing its expectations.

## 1. Fixtures and Independence

| Name | Value |
|---|---|
| Fixture date | 2026-12-14 |
| Fixed "now" (`TimeSource` stub) | 2026-12-14 08:00 |
| G-A1 | Holds FL-101, airline AIR-X, Standard, 10:00–11:00 |
| AIR-X | Standard airline. Holds FL-101 only, unless a row says otherwise. |
| AIR-Q | Standard airline. Holds nothing unless a row says otherwise. |
| AIR-P | Priority airline. Holds nothing unless a row says otherwise. |
| Other gates | G-A2, G-B2, G-C1, G-D1, G-E1, G-E2, G-E3 are empty unless a row says otherwise. |

Every test builds its own store from its Arrange step. No test depends on another test's state. All assignments in the fixtures start at or after 09:00, so none of them interferes with the past-start rule at 08:00.

## 2. Red–Green–Refactor Episodes (Section 7.3)

### Episode 1: Read-only availability with adjacent dates (T-03, T-04)

| Step | What the team did | Result |
|---|---|---|
| **Red** | Wrote T-03: G-A1 holds FL-101 10:00–11:00, and the request for 11:00–12:00 must return AVAILABLE. Implemented the first check with closed comparisons, the same off-by-one the starter had (S-4). | Failed: expected AVAILABLE, observed UNAVAILABLE. The failing check specification is rule R1 from the story card: periods are half-open, so one period ending when another starts is not a conflict. |
| **Green** | Changed both comparisons to strict: the request starts before the existing period ends, and the existing period starts before the request ends. | T-03 passes. |
| **Triangulate** | Wrote T-04: the request ends exactly when the existing period starts. | T-04 passes at once. This shows the rule is symmetric, so no further production change is needed. |
| **Refactor** | Moved the rule into `TimePeriod.overlaps`. The checker calls it. Removed the inline comparisons. | T-01 to T-08 remain green. Review check: no time comparison operators remain outside `TimePeriod`. |

### Episode 2: Time-sensitive booking with the injected `TimeSource` (T-11, T-12)

| Step | What the team did | Result |
|---|---|---|
| **Red 1** | Wrote T-11: with now fixed at 08:00, a request starting at 07:59 must return `START_IN_PAST`. | Does not compile: `START_IN_PAST` and `TimeSource` do not exist yet. The design is missing, which is still a Red. |
| **Green 1 (tempting shortcut)** | Added `START_IN_PAST` and compared the start with the machine's clock inside the coordinator. | Failed: expected `START_IN_PAST`, observed `CONFIRMED`. The machine clock reads 10 December 2026, so 14 December 07:59 is in the future. This Red matters: the test had a hidden dependency on the system clock. It would also pass on any date after 14 December for the wrong reason. |
| **Refactor 1 (DIP)** | Injected `TimeSource` through the coordinator's constructor. The coordinator calls `now()` on it. `SystemTimeSource` is referenced only in the Composition Root. T-11 uses a stub that returns 08:00. | T-11 passes and is deterministic on every date. |
| **Red 2** | Wrote T-12: a start exactly at 08:00 must be accepted. The first draft rejected any start that was not after now. | Failed: expected `CONFIRMED`, observed `START_IN_PAST`. An off-by-one at the clock boundary. |
| **Green 2** | Changed the rule to reject only starts that are before now. | T-12 passes. T-11 still passes. |
| **Cleanup** | Checked that no clock read remains in the domain. | Review check passes. |

## 3. AAA Test Specification Table (Sections 7.1–7.4)

Each row has one Arrange step (fixtures and doubles), one Act step (one call), and an Assert step covering the outcome, the state afterwards, and any interactions with doubles. The last column names the mutant the row is designed to catch. The mutants are not run in this milestone. They define what each test must be able to detect.

**Availability (US-02)**

| ID | Covers | Arrange | Act | Assert | Mutant it catches |
|---|---|---|---|---|---|
| T-01 | AQ-01 | G-B2 has no assignments. | `checkAvailability(G-B2, 09:00–10:00)` | `AVAILABLE`. G-B2 still has 0 assignments. | Empty schedule reported as `UNAVAILABLE`. |
| T-02 | AQ-02 | G-A1 holds FL-101, 10:00–11:00. | `checkAvailability(G-A1, 10:30–11:30)` | `UNAVAILABLE`. G-A1 still holds only FL-101. | Overlap check removed, so the answer is always `AVAILABLE`. |
| T-03 | AQ-03 | G-A1 holds FL-101, 10:00–11:00. | `checkAvailability(G-A1, 11:00–12:00)` | `AVAILABLE`. Still only FL-101. | Closed comparison (`<=`) rejects a period that starts when another ends. |
| T-04 | AQ-03 | G-A1 holds FL-101, 10:00–11:00. | `checkAvailability(G-A1, 09:00–10:00)` | `AVAILABLE`. Still only FL-101. | Closed comparison on the other side of the boundary. |
| T-05 | AQ-04 | G-A1 holds FL-101, 10:00–11:00. G-A2 is empty. | `checkAvailability(G-A2, 10:00–11:00)` | `AVAILABLE`. G-A1 has 1 assignment and G-A2 has 0. | Conflict check ignores the gate ID. |
| T-06 | AQ-05a | G-A1 holds FL-101. | `checkAvailability(G-A1, 10:00–10:00)` | `INVALID_PERIOD`. G-A1 still holds only FL-101. | Zero-length period accepted. |
| T-07 | AQ-05b | G-A1 holds FL-101. | `checkAvailability(G-A1, 11:00–10:00)` | `INVALID_PERIOD`. Still only FL-101. | Reversed period accepted. A negative-length period would overlap everything. |
| T-08 | INV-6, INV-9 | Write spy wraps the store. G-A1 holds FL-101. | `checkAvailability(G-A1, 12:00–13:00)` | `AVAILABLE`. The write spy records 0 saves. | Enquiry records a hold as a side effect. |

**Booking (US-01), including clock, tier, and fault rules**

| ID | Covers | Arrange | Act | Assert | Mutant it catches |
|---|---|---|---|---|---|
| T-09 | US-01 happy path, INV-12 | Clock stub at 08:00. G-A1 holds FL-101 (AIR-X). Notifier spy. | `requestAssignment(FL-202, AIR-X, G-A1, 11:00–12:00, STANDARD)` | `CONFIRMED`. The store holds 2 assignments, including FL-202. The notifier received exactly one notice: FL-202, G-A1, 11:00, 12:00. | Notice sent twice, sent zero times, or sent with the wrong payload. |
| T-10 | US-01 conflict, INV-2, INV-11 | As T-09. | `requestAssignment(FL-303, AIR-X, G-A1, 10:30–11:30, STANDARD)` | `GATE_CONFLICT`. The store still holds only FL-101. The notifier is called 0 times (mock: never). | Conflicting booking stored, or a notice sent on rejection. |
| T-11 | Past-start rule (fixed clock) | Clock stub at 08:00. G-B2 is empty. Notifier mock. | `requestAssignment(FL-404, AIR-X, G-B2, 07:59–09:00, STANDARD)` | `START_IN_PAST`. G-B2 still has 0 assignments. The notifier is called 0 times. | Rule missing, or the clock read from the system instead of `TimeSource`. |
| T-12 | Clock boundary | Clock stub at 08:00. G-B2 is empty. | `requestAssignment(FL-405, AIR-X, G-B2, 08:00–09:00, STANDARD)` | `CONFIRMED`. G-B2 has 1 assignment. The notifier is called once. | Strict "after now" test: a start exactly at now is wrongly refused. |
| T-13 | Standard duration cap, inclusive | Clock at 08:00. G-B2 is empty. | `requestAssignment(FL-406, AIR-X, G-B2, 09:00–12:00, STANDARD)` (180 minutes) | `CONFIRMED`. | Comparison `>=` in place of `>` refuses 180 minutes. |
| T-14 | Standard duration cap, exceeded | Clock at 08:00. G-B2 is empty. | `requestAssignment(FL-407, AIR-X, G-B2, 09:00–12:01, STANDARD)` (181 minutes) | `DURATION_EXCEEDED`. G-B2 still has 0 assignments. The notifier is called 0 times. | Cap missing, or off by one so that 181 minutes is accepted. |
| T-15 | Standard quota boundary | AIR-Q holds 2 Standard assignments: G-A2 and G-C1, both 09:00–10:00. | `requestAssignment(FL-501, AIR-Q, G-B2, 13:00–14:00, STANDARD)` | `CONFIRMED`. AIR-Q now holds 3. | Quota refuses at 2 held (comparison `>= 2`). |
| T-16 | Standard quota exceeded, per airline | AIR-Q holds 3 Standard assignments: G-A2, G-C1, G-D1, all 09:00–10:00. | `requestAssignment(FL-502, AIR-Q, G-B2, 13:00–14:00, STANDARD)` | `QUOTA_EXCEEDED`. AIR-Q still holds 3. G-B2 still has 0. The notifier is called 0 times. | Quota counted per gate instead of per airline. G-B2 is empty, so a per-gate count would wrongly accept. Also: no quota check at all. |
| T-17 | Priority quota boundary, tier routing | AIR-P holds 5 Priority assignments: G-A2, G-C1, G-D1, G-E1, G-E2, all 09:00–10:00. | `requestAssignment(FL-601, AIR-P, G-B2, 13:00–14:00, PRIORITY)` | `CONFIRMED`. AIR-P now holds 6. | Priority evaluated with the Standard quota of 3, which would refuse. |
| T-18 | Priority quota exceeded | AIR-P holds 6 Priority assignments: G-A2, G-C1, G-D1, G-E1, G-E2, G-E3, all 09:00–10:00. | `requestAssignment(FL-602, AIR-P, G-B2, 13:00–14:00, PRIORITY)` | `QUOTA_EXCEEDED`. AIR-P still holds 6. The notifier is called 0 times. | Priority quota not enforced. |
| T-19 | Notification fault, INV-12 | Clock at 08:00. G-B2 is empty. Fault double: sender always throws `NotificationFailedException`. | `requestAssignment(FL-701, AIR-X, G-B2, 09:00–10:00, STANDARD)` | `CONFIRMED_NOTIFICATION_FAILED`. `isConfirmed()` is true. G-B2 holds 1 assignment (stored). The sender was called exactly once. | Retry loop added. Booking rolled back after the failure. Exception passed to the caller instead of an outcome. |
| T-20 | INV-5, data cannot be changed | G-A1 holds FL-101. | The caller tries to add an element to the list returned by `assignmentsForGate(G-A1)`. | The operation is refused. G-A1 still holds only FL-101. | Internal list exposed to callers (the starter's S-1 leak). |
| T-21 | Priority duration cap, inclusive, tier routing | Clock at 08:00. AIR-P holds nothing. G-B2 is empty. | `requestAssignment(FL-603, AIR-P, G-B2, 09:00–15:00, PRIORITY)` (360 minutes) | `CONFIRMED`. | Priority routed to the Standard policy, which refuses anything over 180 minutes. |

**Rows per rule family:** availability 8 (including the Milestone 1 examples AQ-01 to AQ-05 in full), booking 13.

## 4. Policy Contract Cases (LSP conformance)

These cases run against every `BookingPolicy` implementation, including any added later. They back the contract in doc 01, section 9, and they are the test that a subtype like `PriorityWithHistoryPolicy` would fail.

| ID | Input | Expected |
|---|---|---|
| C-1 | Empty airline history, and a request within limits. | Empty result. Empty history must be accepted (P-3). |
| C-2 | A non-empty history. Afterwards, the list and the period are checked. | Neither argument is changed, and the list is still unmodifiable (I-1, P-2). No exception. |
| C-3 | The same inputs, called twice in a row. | The same result both times (I-2). |

## 5. Test Doubles Specification (Section 7.5)

| Double | Kind | What it is | Used in | How the test checks it |
|---|---|---|---|---|
| Fixed time source (08:00) | **Stub** | Returns a canned time. Records nothing. | T-09 to T-21 | Checks the outcome and the state only. It is never asked whether it was called. |
| In-memory schedule store | **Fake** | A working in-memory store that implements `GateScheduleReader`, `AirlineScheduleReader`, and `ScheduleWriter`, returns unmodifiable copies, and behaves like the MVP adapter. | All 21 tests | Checks the store's state after the Act step. |
| Recording notification sender | **Spy** | Keeps every notice it receives in order. | T-09 | Asserts that the list is exactly one notice, equal to the expected payload. |
| Notification sender expectations | **Mock** | Expectations set before the Act step. | T-09 (exactly once); T-10, T-11, T-14, T-16, T-18 (never) | Verifies call counts. Exactly once for a confirmed booking. Zero calls for every rejected booking. |
| Throwing notification sender | **Fault double** | Always throws `NotificationFailedException`. | T-19 | Verifies `CONFIRMED_NOTIFICATION_FAILED`, the stored booking, and exactly one attempt. |
| Recording schedule writer | **Spy** | Wraps the store and counts save calls. | T-08 | Asserts 0 saves. |
| Dummy notifier | **Dummy** | A sender that is passed but never used. | Not needed | Tests T-01 to T-08 construct the checker with a reader only, so no notifier or clock is passed at all. This is the ISP benefit from doc 02. A dummy would be needed only in a design without ISP. |

Verification styles, in words. Exact-once and never-called checks are expectations on the notifier. The state checks are assertions on the store. The stub is never interrogated. An automated version can use the same styles, with a mocking library if the team chooses one.

## 6. Rule Coverage Map

| Rule | Tests |
|---|---|
| `INVALID_PERIOD` (start equal to end, or start after end) | T-06, T-07 |
| Half-open overlap on the same gate (`GATE_CONFLICT`, `UNAVAILABLE`) | T-02, T-03, T-04, T-05, T-10 |
| Gate-agnostic conflict (other gates never conflict) | T-05 |
| `START_IN_PAST` and its boundary | T-11, T-12 |
| `DURATION_EXCEEDED` and the inclusive cap (Standard and Priority) | T-13, T-14, T-21 |
| `QUOTA_EXCEEDED` (per airline, per tier, boundary) | T-15, T-16, T-17, T-18 |
| Tier routing (each tier uses its own policy) | T-17, T-21 |
| Notification: exactly once on confirmation, zero on rejection (INV-11, INV-12) | T-09, T-10, T-11, T-14, T-16, T-18, T-19 |
| Notification failure policy: stored, one attempt, outcome returned | T-19 |
| Enquiry never writes (INV-6, INV-9) | T-08 |
| Returned data cannot be changed (INV-5) | T-20 |
| Wiring: all tiers have a policy (INV-13) | Wiring check W-1 (below) |

**Wiring checks (specified for the Composition Root):**
- **W-1.** Building the booking coordinator with a policy map that lacks one tier fails at construction.
- **W-2.** The availability checker and the booking coordinator share one store. A booking made through the coordinator is visible to the next enquiry.

## 7. Summary

Twenty-one AAA test cases cover the five Milestone 1 acceptance examples in full (T-01 to T-07 include AQ-01 to AQ-05), the booking path, the clock rule, both tier policies, the notification failure policy, and the immutability guarantee. Each row names the mutant it catches. Two Red–Green–Refactor episodes show the two riskiest decisions being driven by tests, not written and then checked.
