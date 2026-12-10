# 02 — Initial Object-Oriented Domain Model & Encapsulation Fix

## 1. Starter Smell Diagnosis
The AMS already exists. Its gate-assignment code is a single monolithic class `GateCoordinator` (see `docs/00-existing-system-and-smells.pdf`). These are its seven smells and how our new design fixes each one:

| # | Smell / leak | Why it is a problem | Fix |
|---|---|---|---|
| S-1 | `public List<GateAssignment> getAssignments()` returns the **internal mutable list** | Any caller can add, remove or reorder assignments and bypass every rule (**encapsulation leak**) | Keep list `private final`; expose only an **unmodifiable copy** (`List.copyOf`) |
| S-2 | `GateAssignment` has **public mutable fields** (`gateId`, `start`, `end`) | Record can be changed after validation; identity and period can silently become invalid | Make fields `private final`; immutable class, no setters |
| S-3 | **No interval invariant**: start == end or end < start accepted | Zero/negative periods break overlap logic | `TimePeriod` constructor rejects them; an invalid `TimePeriod` can never exist |
| S-4 | Overlap check written inline with `<=` / `>=` | Adjacent flights wrongly rejected (off-by-one at boundary) | `TimePeriod.overlaps()` implements `[start, end)`: `a.start < b.end && b.start < a.end` |
| S-5 | Tier limits and messages **hard-coded** inside one method | Rules scattered; low cohesion; hard to test | `TierPolicy` owns limits (used from US-05) |
| S-6 | Validation, rules and `System.out.println` mixed in one method | Cannot test without console; high coupling to I/O | Domain returns result objects; a separate console adapter prints |
| S-7 | Returns `boolean`/`String` for outcomes | Callers cannot tell *why* a request failed | `AssignmentConfirmation` / `AvailabilityResult` with explicit outcome |

## 2. Domain Invariants
| ID | Invariant | Owner |
|---|---|---|
| INV-1 | A `TimePeriod` always has `start < end` (both non-null). | `TimePeriod` |
| INV-2 | Two active assignments for the **same gate** never overlap under `[start, end)`. | `GateAssignmentCoordinator` |
| INV-3 | Assignments for **different gates** never conflict with each other. | `GateAssignmentCoordinator` |
| INV-4 | A `GateAssignment` is immutable after creation. | `GateAssignment` |
| INV-5 | The internal assignment collection is never exposed mutably. | `GateAssignmentCoordinator` |
| INV-6 | An availability **enquiry never changes state**. | `GateAssignmentCoordinator` |
| INV-7 | Gate ID and flight reference are non-blank. | `GateAssignment` |
| INV-8 | (US-05) Active assignments per airline ≤ tier max; period length ≤ tier cap. | `TierPolicy` + Coordinator |

## 3. UML Class Diagram
```mermaid
classDiagram
    class GateAssignmentCoordinator {
        -List~GateAssignment~ assignments
        -TierPolicy tierPolicy
        +checkAvailability(gateId: String, start: LocalDateTime, end: LocalDateTime) AvailabilityResult
        +requestAssignment(flightRef: String, gateId: String, start: LocalDateTime, end: LocalDateTime, tier: AirlineTier) AssignmentConfirmation
        +assignmentsForGate(gateId: String) List~GateAssignment~
        -hasConflict(gateId: String, period: TimePeriod) boolean
    }
    class GateAssignment {
        -String flightRef
        -String gateId
        -TimePeriod period
        -AirlineTier tier
        +getFlightRef() String
        +getGateId() String
        +getPeriod() TimePeriod
        +getTier() AirlineTier
    }
    class TimePeriod {
        -LocalDateTime start
        -LocalDateTime end
        +TimePeriod(start: LocalDateTime, end: LocalDateTime)
        +getStart() LocalDateTime
        +getEnd() LocalDateTime
        +overlaps(other: TimePeriod) boolean
        +lengthInMinutes() long
    }
    class AvailabilityResult {
        <<enumeration>>
        AVAILABLE
        UNAVAILABLE
        INVALID_PERIOD
    }
    class AssignmentConfirmation {
        -Outcome outcome
        -String message
        -GateAssignment assignment
        +isConfirmed() boolean
        +getOutcome() Outcome
        +getMessage() String
    }
    class AirlineTier {
        <<enumeration>>
        STANDARD
        PRIORITY
    }
    class TierPolicy {
        +maxActiveAssignments(tier: AirlineTier) int
        +maxDurationMinutes(tier: AirlineTier) long
    }
    GateAssignmentCoordinator "1" *-- "0..*" GateAssignment : owns
    GateAssignment *-- "1" TimePeriod : has
    GateAssignment --> AirlineTier
    GateAssignmentCoordinator --> TierPolicy : uses
    GateAssignmentCoordinator ..> AvailabilityResult : returns
    GateAssignmentCoordinator ..> AssignmentConfirmation : returns
    AssignmentConfirmation o-- "0..1" GateAssignment
    TierPolicy ..> AirlineTier
```
Visibility: `-` private, `+` public. `AssignmentConfirmation.Outcome` = `CONFIRMED | GATE_CONFLICT | INVALID_PERIOD | QUOTA_EXCEEDED | DURATION_EXCEEDED` (last two arrive with US-05).

## 4. Scenario Responsibility Walkthrough
**Starting state:** Gate `G-A1` holds one assignment: `FL-101`, `[2026-12-14 10:00, 11:00)`, STANDARD.

### Scenario 1 — Valid request: `FL-202` on `G-A1`, `[11:00, 12:00)`
| Step | Who acts | Invariant kept |
|---|---|---|
| 1 | Caller calls `coordinator.requestAssignment(FL-202, G-A1, 11:00, 12:00, STANDARD)` | — |
| 2 | Coordinator builds `new TimePeriod(11:00, 12:00)` | `TimePeriod` checks **INV-1** (11:00 < 12:00 ✔) |
| 3 | Coordinator `hasConflict` compares with FL-101 using `TimePeriod.overlaps`: `11:00 < 11:00` is false, so no overlap | **INV-2**: Coordinator decides; `TimePeriod` supplies the half-open overlap rule |
| 4 | Coordinator creates an immutable `GateAssignment` and stores it privately | **INV-4**, **INV-5** |
| 5 | Returns `AssignmentConfirmation(CONFIRMED)` | Caller learns the outcome without touching internals |

### Scenario 2 — Conflicting request: `FL-303` on `G-A1`, `[10:30, 11:30)`
| Step | Who acts | Invariant kept |
|---|---|---|
| 1 | Coordinator builds `TimePeriod(10:30, 11:30)`; it is valid | **INV-1** |
| 2 | Coordinator `hasConflict`: `10:30 < 11:00 && 10:00 < 11:30` → overlap | **INV-2** |
| 3 | Coordinator refuses and **stores nothing** | State unchanged |
| 4 | Returns `AssignmentConfirmation(GATE_CONFLICT)` with a message naming the clash | Caller gets an identifiable reason, not a console print |

**Invalid period:** if `start >= end`, `TimePeriod` refuses to be created and the coordinator returns `INVALID_PERIOD` (AQ-05) without touching its state.

**Responsibility summary:** `TimePeriod` guarantees valid intervals and the overlap rule; `GateAssignment` guarantees immutability; `GateAssignmentCoordinator` guarantees no double-booking and hides its collection; `AvailabilityResult`/`AssignmentConfirmation` carry outcomes; I/O lives outside the domain.
