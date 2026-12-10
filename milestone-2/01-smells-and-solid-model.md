# 01 — Code-Smell Diagnosis & SRP / OCP / LSP Design Model

**Milestone 2 · Sprint 1 · Owner:** Yasmen Ahmad (OO Model Lead) · **Status:** Ready for peer PR review

This document builds on Milestone 1 (docs 01–05). The Milestone 1 documents are not edited. Where this milestone changes scope, a class or an invariant, the change is recorded here as a decision note (DN-03 onward) or a design gap (G-1 onward).

## 0. Sprint 1 Scope for Milestone 2

Milestone 2 requires booking rules, a time-sensitive rule, and a notification failure policy in Sprint 1. Milestone 1 deferred booking and notifications. This table records the change.

| Item | Milestone 1 status | Milestone 2 status | Reference |
|---|---|---|---|
| US-02 Inspect gate availability | Sprint 1 | Sprint 1, unchanged | AQ-01 to AQ-05 |
| EN-01 Check gate and AAA harness | Sprint 1 enabler | Sprint 1, specified only (no code in this milestone) | Sprint 2 extends the check to Milestone 2 |
| US-01 Assign flight to gate | Deferred | **Pulled into Sprint 1** (design and AAA specification) | DN-03 |
| US-05 Tier quotas and duration caps | Should, later | **Partly pulled in**: the two policy classes carry the A-2 limits | DN-03; A-2 still needs confirmation |
| Notification when a booking is confirmed | Out of scope (vision, section 1) | **Design-only port** (`NotificationSender`); no real channel | DN-03 |
| US-03 Release assignment, US-04 Gate-agent view | Deferred | Deferred | Sprint 2 |
| Authentication, persistence, concurrency, turnaround buffer, time zones | Deferred | Deferred | DN-01, DN-02, A-3, A-4 |

**DN-03 — Scope change for Sprint 1**
- **Choice:** Sprint 1 designs and tests the booking path (US-01) alongside the read-only enquiry (US-02). The tier limits from US-05 enter as two policy classes. Notifications enter as a design-only port.
- **Rationale:** The Milestone 2 brief requires booking rules, a clock-based rule, and a notification failure policy. None of these can be specified without the booking path.
- **Current limitation:** The booking path is specified and tested on paper only. No channel delivers real notifications. The quota and duration values (A-2) are unconfirmed.
- **Revisit trigger:** The Product Owner does not accept the pull-in at the Sprint 1 review. Then US-01 moves to Sprint 2, and this design carries over unchanged.

### 0.1 Design gaps found in the Milestone 1 model

Working the Milestone 1 acceptance examples against booking rules exposed four gaps. Each is resolved here.

| ID | Gap in Milestone 1 | Resolution in Milestone 2 |
|---|---|---|
| G-1 | INV-1 says the `TimePeriod` constructor rejects start ≥ end, but AQ-05 requires an `INVALID_PERIOD` **result** for `[10:00, 10:00)` and `[11:00, 10:00)`. If the constructor throws, the coordinator can never return that result. | Public methods take raw start and end values. `TimePeriod.between(start, end)` returns an empty optional for an invalid pair, and the coordinator maps empty to `INVALID_PERIOD`. An invalid `TimePeriod` object still cannot exist, so INV-1 holds. |
| G-2 | Quota A-2 is "per airline", but `GateAssignment` has no airline. | Add a non-blank `airlineCode` to the booking request and to `GateAssignment`. INV-7 is extended to cover it. |
| G-3 | Past-start rejection, needed for the Clock tests, has no outcome. | Add `START_IN_PAST` to the outcome list. |
| G-4 | INV-6 ("an enquiry never changes state") is enforced only by discipline, because one class both reads and writes. | Split into `GateAvailabilityChecker` (reads only) and `GateBookingCoordinator` (reads and writes). The checker has no write capability, so the type system enforces INV-6. |

### 0.2 New assumptions

| ID | Assumption | Confirm by |
|---|---|---|
| A-6 | An availability enquiry is a schedule question only. It does not apply the past-start rule, so a past period returns the schedule answer. | Product Owner, Sprint 1 review |
| A-7 | Every stored assignment counts as active, because release (US-03) is deferred. | Before US-03 is Ready |
| A-8 | Each assignment has exactly one airline code, and airline codes are non-blank strings. | Sprint 1 |

## 1. Starter Baseline (Before)

The starter source is not in the repository. This "before" model is reconstructed from the smell register in Milestone 1 (doc 02, section 1, S-1 to S-7) and the baseline capability in Milestone 1 (doc 01, section 2). Replace it with the starter's actual signatures if the team has the original file.

```mermaid
classDiagram
    class GateCoordinator {
        -List~GateAssignment~ assignments
        -int MAX_STANDARD_ASSIGNMENTS = 3
        -long MAX_STANDARD_MINUTES = 180
        +assignGate(flightRef, gateId, start, end, tier) void
        +getAssignments() List~GateAssignment~
        -checkLimits(airline, start, end) String
        -printResult(message) void
    }
    class GateAssignment {
        +String flightRef
        +String gateId
        +LocalDateTime start
        +LocalDateTime end
        +String tier
    }
    GateCoordinator "1" *-- "0..*" GateAssignment : holds
```

Every responsibility sits in one class: rules, limits, storage, output, and result text. `getAssignments()` returns the internal list (S-1), and `GateAssignment` has public mutable fields (S-2).

## 2. Change-Pressure Analysis (Section 5.1)

| ID | Reason to change | Status | Part of the starter that reacts |
|---|---|---|---|
| CP-1 | Tier rules change. The A-2 limits are unconfirmed, and a third tier may be added. | Pending confirmation | Hard-coded limits and tier branches inside `assignGate` |
| CP-2 | Output changes: console today, a real notification channel later, and View B wording. | Planned | `printResult` mixed into the rule logic |
| CP-3 | Time rules change: the past-start rule now, the turnaround buffer (A-3) and time zones (A-4) later. | Planned | No clock abstraction. Each new time rule would edit the same method. |
| CP-4 | Storage changes: in-memory now, persistence when the DN-01 revisit trigger fires. | Planned | Public mutable list returned by `getAssignments` |
| CP-5 | Request shape changes: the airline code is added (G-2). | Known | Five-parameter method with no airline |
| CP-6 | Read path changes: the availability enquiry (US-02) and the gate-agent view (US-04). | Planned | Reads share the write method and its output |

## 3. Structural Smell Diagnosis (Section 5.1)

| ID | Smell | Evidence in the starter | Milestone 1 link | Pressures that hit it |
|---|---|---|---|---|
| SM-1 | God Class | `GateCoordinator` holds the rules, the limits, the schedule, the console output, and the result text | S-5, S-6 | CP-1 to CP-6 |
| SM-2 | Long Method | `assignGate` validates, checks conflicts, applies tier limits, stores, and prints | S-6 | CP-1, CP-2 |
| SM-3 | Divergent Change | One class must be edited for policy, output, time, storage, and wording changes | Derived | CP-1 to CP-4 |
| SM-4 | Primitive Obsession | Tier and outcome are strings; limits are magic numbers 3 and 180; a period is two raw timestamps | S-3, S-5, S-7 | CP-1, CP-3 |
| SM-5 | Encapsulation leak | `getAssignments` returns the internal list; `GateAssignment` has public mutable fields | S-1, S-2 | CP-4 |
| SM-6 | Long Parameter List | `assignGate(flightRef, gateId, start, end, tier)` has no airline and grows with each rule | Derived (G-2) | CP-5 |

## 4. After Model: SRP, OCP and DIP (Sections 5.2–5.3)

```mermaid
classDiagram
    class GateAvailabilityChecker {
        -GateScheduleReader reader
        +checkAvailability(gateId, start, end) AvailabilityResult
    }
    class GateBookingCoordinator {
        -GateScheduleReader gateReader
        -AirlineScheduleReader airlineReader
        -ScheduleWriter writer
        -Map~AirlineTier,BookingPolicy~ policies
        -TimeSource clock
        -NotificationSender notifier
        +requestAssignment(request) AssignmentConfirmation
    }
    class BookingRequest {
        <<record>>
        +String flightRef
        +String airlineCode
        +String gateId
        +LocalDateTime start
        +LocalDateTime end
        +AirlineTier tier
    }
    class GateScheduleReader {
        <<interface>>
        +assignmentsForGate(gateId) List~GateAssignment~
    }
    class AirlineScheduleReader {
        <<interface>>
        +assignmentsForAirline(airlineCode) List~GateAssignment~
    }
    class ScheduleWriter {
        <<interface>>
        +save(assignment) void
    }
    class BookingPolicy {
        <<interface>>
        +violation(period, airlineAssignments) Optional~Outcome~
    }
    class StandardBookingPolicy {
        +violation(period, airlineAssignments) Optional~Outcome~
    }
    class PriorityBookingPolicy {
        +violation(period, airlineAssignments) Optional~Outcome~
    }
    class TimeSource {
        <<interface>>
        +now() LocalDateTime
    }
    class NotificationSender {
        <<interface>>
        +send(notice) void
    }
    class InMemoryScheduleStore {
        <<Fake>>
    }
    class SystemTimeSource
    class ConsoleNotificationSender
    class TimePeriod {
        +between(start, end) Optional~TimePeriod~
        +overlaps(other) boolean
        +lengthInMinutes() long
    }
    class GateAssignment {
        <<immutable>>
        +String flightRef
        +String airlineCode
        +String gateId
        +TimePeriod period
        +AirlineTier tier
    }
    class AssignmentConfirmation {
        +Outcome outcome
        +String message
        +GateAssignment assignment
        +isConfirmed() boolean
    }
    class AvailabilityResult {
        <<enumeration>>
        AVAILABLE
        UNAVAILABLE
        INVALID_PERIOD
    }
    class AirlineTier {
        <<enumeration>>
        STANDARD
        PRIORITY
    }
    class GateAssignmentNotice {
        <<record>>
        +String flightRef
        +String gateId
        +LocalDateTime start
        +LocalDateTime end
    }
    class NotificationFailedException {
        <<exception>>
    }
    GateAvailabilityChecker ..> GateScheduleReader
    GateAvailabilityChecker ..> TimePeriod
    GateAvailabilityChecker ..> AvailabilityResult
    GateBookingCoordinator ..> GateScheduleReader
    GateBookingCoordinator ..> AirlineScheduleReader
    GateBookingCoordinator ..> ScheduleWriter
    GateBookingCoordinator ..> BookingPolicy : one per tier
    GateBookingCoordinator ..> TimeSource
    GateBookingCoordinator ..> NotificationSender
    GateBookingCoordinator ..> BookingRequest
    GateBookingCoordinator ..> AssignmentConfirmation
    GateBookingCoordinator ..> GateAssignmentNotice
    GateAssignment *-- TimePeriod
    GateAssignment --> AirlineTier
    AssignmentConfirmation o-- GateAssignment
    InMemoryScheduleStore ..|> GateScheduleReader
    InMemoryScheduleStore ..|> AirlineScheduleReader
    InMemoryScheduleStore ..|> ScheduleWriter
    StandardBookingPolicy ..|> BookingPolicy
    PriorityBookingPolicy ..|> BookingPolicy
    SystemTimeSource ..|> TimeSource
    ConsoleNotificationSender ..|> NotificationSender
    NotificationSender ..> NotificationFailedException : declares
```

The outcome values for `AssignmentConfirmation` are listed in the table below. `AvailabilityResult` is unchanged from Milestone 1.

| Outcome | Meaning | `isConfirmed()` |
|---|---|---|
| `CONFIRMED` | Stored and notified | true |
| `CONFIRMED_NOTIFICATION_FAILED` | Stored; the single notification attempt failed (section 5 of doc 02) | true |
| `GATE_CONFLICT` | Same gate overlaps the period | false |
| `INVALID_PERIOD` | Start is not before end | false |
| `START_IN_PAST` | Start is before the current time | false |
| `DURATION_EXCEEDED` | Period is longer than the tier cap | false |
| `QUOTA_EXCEEDED` | Airline already holds the tier quota | false |

**Three SRP moves drive the model.** The availability checker and the booking coordinator are split, so the read path cannot write (G-4). The tier rules move out of the coordinator into `BookingPolicy` implementations (CP-1). Output, time, and storage each sit behind an interface owned by the client that uses it (CP-2 to CP-4).

## 5. Responsibility Allocation Table

| Responsibility | Before (starter) | After (owner) | Reason for this owner |
|---|---|---|---|
| Validate that start is before end | Inline in `assignGate` | `TimePeriod.between` | The value that holds the interval owns its validity (INV-1) |
| Decide whether two half-open periods overlap | Inline comparisons, with the off-by-one at the boundary (S-4) | `TimePeriod.overlaps` | One rule, one place, tested directly |
| No double-booking on one gate (INV-2) | Inline in `assignGate` | `GateBookingCoordinator`, using `GateScheduleReader` and `TimePeriod.overlaps` | The booking decision needs the schedule. This is an invariant, not a tier rule. |
| Read-only availability answer | Shares the write method | `GateAvailabilityChecker` (depends on `GateScheduleReader` only) | Reads only; no write capability (G-4) |
| Past-start rule | Missing | `GateBookingCoordinator`, reading `TimeSource` | Time-sensitive decision; the clock is injected |
| Tier duration cap | Hard-coded 180 in `assignGate` | `StandardBookingPolicy`, `PriorityBookingPolicy` | Changes when tier rules change (CP-1) |
| Tier quota | Hard-coded 3 in `assignGate` | Same policy classes | Same reason |
| Choosing the policy for a tier | `if` branches | Policy map supplied at construction | Adding a tier does not edit the coordinator (OCP) |
| Storing an assignment | Private list in `GateCoordinator` | `ScheduleWriter`, implemented by `InMemoryScheduleStore` | Changes with storage (CP-4) |
| Exposing schedule data | Internal list returned (S-1) | `GateScheduleReader` and `AirlineScheduleReader` return unmodifiable copies | Read contract with no leak (INV-5) |
| Telling the caller about a confirmed booking | `System.out.println` (S-6) | `NotificationSender` port; `ConsoleNotificationSender` adapter | Output changes (CP-2) without touching rules |
| Reporting outcomes | Strings and booleans (S-7) | `AssignmentConfirmation`, `AvailabilityResult` | Callers can see why a request failed |
| Current time | Not available to the rules | `TimeSource` port; `SystemTimeSource` adapter | Makes time-based rules testable (DIP) |
| Wiring objects together | Created inside the starter | `GateAssignmentModule` (Composition Root) | One place decides which implementation is used (DIP) |

`TierPolicy` from Milestone 1 is replaced by the `BookingPolicy` family.

## 6. How OCP Is Achieved

Adding a new tier takes three steps. Add the enum value. Write one class that implements `BookingPolicy`. Add one entry to the policy map in the Composition Root. `GateBookingCoordinator`, `TimePeriod`, the readers, and the availability checker do not change.

The `AirlineTier` enum itself is closed. Open/closed applies to rule behaviour: new behaviour arrives as a new policy, and existing coordinator logic is not edited. If a tier is added without a policy, the Composition Root fails at start-up rather than at the first booking (INV-13).

## 7. Rule Evaluation Order

**Booking (`GateBookingCoordinator.requestAssignment`).** The first failing rule decides the outcome, and evaluation stops there.

| Order | Rule | Source | Outcome if violated |
|---|---|---|---|
| 1 | Period is valid (`TimePeriod.between` returns a value) | INV-1, AQ-05 | `INVALID_PERIOD` |
| 2 | Start is not before the current time (from `TimeSource`) | Past-start rule | `START_IN_PAST` |
| 3 | No assignment on the same gate overlaps the period | INV-2, AQ-02, R1 | `GATE_CONFLICT` |
| 4a | Duration is within the tier cap | Policy (A-2) | `DURATION_EXCEEDED` |
| 4b | Airline holds fewer assignments than the tier quota | Policy (A-2, A-7) | `QUOTA_EXCEEDED` |
| 5 | Store the assignment | INV-4, INV-5 | (no rejection) |
| 6 | Send one notice | Notification port | `CONFIRMED` or `CONFIRMED_NOTIFICATION_FAILED` |

Rejections at steps 1 to 4 store nothing and send nothing. Step 4a comes before 4b, so a request over the duration cap reports `DURATION_EXCEEDED` even when the quota is also full. The order is fixed, so each test can expect one outcome.

**Availability (`GateAvailabilityChecker.checkAvailability`).** Step 1 is the same validity check and returns `INVALID_PERIOD`. Step 2 returns `UNAVAILABLE` if any assignment on the gate overlaps the period. Otherwise the result is `AVAILABLE`. The clock is not consulted (A-6).

## 8. Invariants After Milestone 2

| ID | Invariant | Owner |
|---|---|---|
| INV-1 | A `TimePeriod` always has start before end, and both are non-null. | `TimePeriod` |
| INV-2 | Active assignments on the same gate never overlap under `[start, end)`. | `GateBookingCoordinator` |
| INV-3 | Assignments on different gates never conflict. | `GateBookingCoordinator` |
| INV-4 | A `GateAssignment` is immutable after creation. | `GateAssignment` |
| INV-5 | The internal assignment collection is never exposed mutably. | Store behind the reader interfaces |
| INV-6 | An availability enquiry never changes state. | `GateAvailabilityChecker` (no write capability) |
| INV-7 | Gate ID, airline code, and flight reference are non-blank. (Extended with `airlineCode`, G-2.) | `GateAssignment`, `BookingRequest` |
| INV-8 | Active assignments per airline are within the tier quota; period length is within the tier cap. | `BookingPolicy` implementations, checked by `GateBookingCoordinator` (rules 4a and 4b) |
| INV-9 | The availability checker cannot write. | `GateAvailabilityChecker`, by its constructor dependencies |
| INV-10 | Policies are pure: no I/O, no clock reads, no mutation of arguments. | `BookingPolicy` implementations |
| INV-11 | A rejected request stores nothing and sends nothing. | `GateBookingCoordinator` |
| INV-12 | A confirmed booking produces exactly one notification attempt. | `GateBookingCoordinator` |
| INV-13 | Every `AirlineTier` value has a policy when the coordinator is built. | `GateBookingCoordinator` construction, wired by the Composition Root |

## 9. Behavioural Contract: BookingPolicy (Section 5.4)

**Operation:** `violation(period: TimePeriod, airlineAssignments: List of GateAssignment) → Optional of Outcome`

The operation returns an empty optional when the request satisfies the policy. It returns the first rule the request breaks otherwise.

**Preconditions** (the caller must satisfy these)

| ID | Precondition | Guaranteed by |
|---|---|---|
| P-1 | `period` is a valid `TimePeriod`: non-null, with start before end. | The type. Only `TimePeriod.between` creates one. |
| P-2 | `airlineAssignments` is non-null, is an unmodifiable copy, contains only assignments for the request's airline, and does not contain the request being checked. | `GateBookingCoordinator`, which reads the schedule before storing anything |
| P-3 | `airlineAssignments` may be empty. Empty history is valid input. | The contract. A subtype cannot make empty history illegal. |

**Postconditions** (the policy guarantees these)

| ID | Postcondition |
|---|---|
| Q-1 | Returns empty if and only if the request satisfies this policy. |
| Q-2 | If present, the outcome is `DURATION_EXCEEDED` or `QUOTA_EXCEEDED`, and nothing else. |
| Q-3 | Never returns `CONFIRMED`, `CONFIRMED_NOTIFICATION_FAILED`, `GATE_CONFLICT`, `INVALID_PERIOD`, or `START_IN_PAST`. Those belong to the coordinator. |
| Q-4 | Never returns null, and never throws for input that meets P-1 to P-3. |

**Invariants of the policy** (true before and after every call)

| ID | Invariant |
|---|---|
| I-1 | Does not modify `period` or `airlineAssignments`. |
| I-2 | Deterministic: the same inputs give the same output every time. |
| I-3 | Stateless: the only fields are constants. |
| I-4 | No I/O and no clock reads. |

**Concrete values** (inside the implementations, not part of the contract)

| Policy | Duration cap (inclusive) | Quota: refuse when the airline already holds |
|---|---|---|
| `StandardBookingPolicy` | 180 minutes | 3 assignments |
| `PriorityBookingPolicy` | 360 minutes | 6 assignments |

Reading the boundaries: a 180-minute request passes and a 181-minute request fails. An airline holding 2 Standard assignments may take a third. An airline holding 3 may not take a fourth.

## 10. LSP Violation Example and How the Contract Prevents It (Section 5.5)

**The subtype violation.** A future developer wants a rule that a priority airline must already hold at least one assignment. They subclass `PriorityBookingPolicy` as `PriorityWithHistoryPolicy`. Its `violation` operation throws an exception when `airlineAssignments` is empty, and otherwise calls the superclass.

**What breaks:**
- **Precondition strengthened.** P-3 says empty history is valid input. The subtype rejects it by throwing, so a caller who was correct for the base type now fails.
- **Exception for valid input.** Q-4 says no throw for valid input. The coordinator does not catch runtime exceptions (doc 02, section 5), so a priority airline's first booking would abort the request instead of returning an outcome.
- **Result.** Substitution fails at run time, not at compile time. A caller of `BookingPolicy` would have to know which subtype it holds, which is the failure LSP is meant to prevent.

**How the contract prevents it:**
- P-3 and Q-4 are written into the contract, so the subtype is wrong by definition. The review checklist asks reviewers to compare every override's preconditions and exceptions with the base contract.
- A shared contract test suite runs against every `BookingPolicy` implementation (cases C-1 to C-3 in doc 03). Case C-1 sends empty history for a request within limits and expects an empty result. The subtype fails C-1 at once.
- A rule that needs history is a different rule. The right design is a separate policy, with its own outcome, composed into the map for that tier. It is not a stricter subtype of an existing policy.

**Second variant (shared-state mutation).** A subtype appends a placeholder to `airlineAssignments` to "reserve" a slot. The coordinator passes an unmodifiable copy (P-2, INV-5), so the append fails with an unsupported-operation error. I-1 and Q-4 forbid it anyway. The copy means no policy can change the coordinator's data through its argument.

## 11. Where the Design Stops (Section 5.7)

Each row is a tempting abstraction that was not built.

| Tempting abstraction | Decision | Reason |
|---|---|---|
| A generic rule engine or chain of rules | Not built. The coordinator checks four rules in a fixed, explicit order. | Four rules in one fixed order. A chain adds indirection with no second use. |
| Policies for the conflict and past-start checks | Not built. They stay in the coordinator. | They are invariants and time rules. They do not vary by tier. |
| One parameterised policy class for both tiers | Not built. Two named classes. | The team and the airport talk about the tiers by name. Under the Rule of Three, the shared rule shape is extracted only when a third policy needs it. |
| A generic `Repository<T>` | Not built. `GateScheduleReader`, `AirlineScheduleReader`, and `ScheduleWriter` are specific. | Only one aggregate, the gate schedule, exists. |
| A plugin loader or configuration file for policies | Not built. The policy map is built in the Composition Root. | Tiers are fixed in the enum. A loader needs a registry with no second user. |
| An event bus for notifications | Not built. The coordinator calls the sender directly. | One listener and one outcome. |
| A time-zone abstraction | Not built. `TimeSource` returns a local date-time. | A-4 says local time only. |
| A retry decorator for notifications | Not built. | The failure policy in doc 02 allows one attempt. |

Each class and rule in this document maps to test cases in doc 03 (rule coverage map, section 6).
