# M2-01 — Smells and SOLID Design Model (SRP, OCP, LSP)

After Milestone 1 the encapsulation leaks (S-1 to S-7) are fixed. The coordinator is safe, but it still does too much. This document shows what still hurts and how we split it.

## 1. Change Pressures and Smells
### Reasons to change (change pressures)
| ID | Reason the coordinator would have to change | Example |
|---|---|---|
| CP-1 | Tier rules change | Add a third tier or change the Standard limit |
| CP-2 | Conflict rule changes | Airport asks for a turnaround buffer between flights (assumption A-3) |
| CP-3 | Notification channel changes | Console message becomes a display-board or SMS message |
| CP-4 | Storage changes | In-memory list becomes a database (decision DN-01 trigger) |

### Structural smells
| Smell | Where | Evidence |
|---|---|---|
| **God Class** | `GateAssignmentCoordinator` | Validates, applies tier rules, checks conflicts, stores, notifies, reads the time |
| **Long Method** | `requestAssignment` | One method with many nested `if` checks |
| **Divergent Change** | Coordinator | CP-1 to CP-4 all force edits in the same class |
| **Primitive Obsession** | Parameters and tier checks | `gateId`, `flightRef`, `airlineCode` are plain `String`s; tier handled with `if (tier == STANDARD) ... else ...`; five loose parameters in one call |

## 2. Before and After UML (SRP and OCP)
### Before
```mermaid
classDiagram
    class GateAssignmentCoordinator {
        -List~GateAssignment~ assignments
        +requestAssignment(flightRef, airlineCode, gateId, start, end, tier) AssignmentConfirmation
        -applyTierRules(tier, period, activeCount) boolean
        -printMessage(text) void
    }
    note for GateAssignmentCoordinator "if tier == STANDARD ... else ...\nuses LocalDateTime.now() directly\nprints to the console itself"
    class GateAssignment
    class TimePeriod
    GateAssignmentCoordinator "1" *-- "0..*" GateAssignment
    GateAssignment *-- TimePeriod
```

### After
```mermaid
classDiagram
    class GateAssignmentCoordinator {
        -AssignmentStore store
        -Clock clock
        -NotificationSender sender
        -Map~AirlineTier,GatePolicy~ policies
        +checkAvailability(gateId: String, start: LocalDateTime, end: LocalDateTime) AvailabilityResult
        +requestAssignment(request: AssignmentRequest) AssignmentConfirmation
    }
    class AssignmentRequest {
        -String flightRef
        -String airlineCode
        -String gateId
        -LocalDateTime start
        -LocalDateTime end
        -AirlineTier tier
    }
    class GatePolicy {
        <<interface>>
        +evaluate(period: TimePeriod, activeCount: int) PolicyDecision
    }
    class StandardPolicy
    class PriorityPolicy
    class PolicyDecision {
        <<enumeration>>
        ALLOWED
        QUOTA_EXCEEDED
        DURATION_EXCEEDED
    }
    class TimePeriod
    class GateAssignment
    GatePolicy <|.. StandardPolicy
    GatePolicy <|.. PriorityPolicy
    GateAssignmentCoordinator --> GatePolicy : uses by tier
    GateAssignmentCoordinator ..> AssignmentRequest : receives
    GatePolicy ..> PolicyDecision : returns
    GateAssignmentCoordinator "1" o-- "0..*" GateAssignment
    GateAssignment *-- TimePeriod
```
`AssignmentStore`, `Clock` and `NotificationSender` are the narrow interfaces designed in `02-interfaces-and-dip.md`.

**OCP in one line:** adding a Government tier means writing one new class `GovernmentPolicy` and adding one entry to the policy map. `GateAssignmentCoordinator` is not edited.

## 3. Responsibility Allocation Table
| Class | Single responsibility | What it no longer does |
|---|---|---|
| `GateAssignmentCoordinator` | Orchestrates one request: validate, apply policy, check conflict, save, notify | Tier `if/else`, printing, reading the system time, owning the storage |
| `GatePolicy` (`StandardPolicy`, `PriorityPolicy`) | Decide if a period and an airline's active count are allowed for one tier | Nothing else; no storage, no I/O |
| `TimePeriod` | Valid `[start, end)` interval and the overlap rule | — |
| `AssignmentRequest` | Carry one request's data in one object | Replaces five loose parameters |
| `GateAssignment` | Immutable record of one confirmed assignment | — |
| `AssignmentConfirmation` / `AvailabilityResult` | Carry the outcome | — |

Tier limits (assumption A-2): Standard = 3 active, 180 min; Priority = 6 active, 360 min.

## 4. Where We Stopped Abstracting
We deliberately did **not** add:
- an interface for `TimePeriod` or the overlap rule (there is only one correct rule: `[start, end)`);
- a plugin system or configuration file for policies (two tiers are enough; the map in the composition root is simple);
- a separate class for each outcome (an enumeration is enough);
- a repository for each entity (one `AssignmentStore` covers everything in Sprint 1).

Abstractions are added when a real change pressure appears, not before (avoids over-engineering).

## 5. Policy Contract and LSP
**Contract of `GatePolicy.evaluate(period, activeCount)`**
| Part | Rule |
|---|---|
| Preconditions | `period` is not null and already valid (guaranteed by `TimePeriod`); `activeCount >= 0` |
| Postconditions | Returns a non-null `PolicyDecision`. `DURATION_EXCEEDED` if the period is longer than the tier cap; otherwise `QUOTA_EXCEEDED` if `activeCount` has reached the tier maximum; otherwise `ALLOWED` |
| Invariants | Pure and deterministic: same input gives same output; no side effects, no I/O, no shared mutable state; never throws for valid input |

**Example of an LSP violation.** A new `GovernmentPolicy implements GatePolicy` that throws `IllegalStateException` when `activeCount > 10`, and rejects any period that starts less than 24 hours from now by throwing an exception. This **strengthens the precondition** (valid input is now refused) and **breaks the postcondition** (it no longer always returns a decision). The coordinator would crash for a request that is perfectly valid under the interface.

**How the contract prevents it.**
1. The contract above is written next to the interface, so every implementer sees what is allowed.
2. A shared contract test runs the same checks against every policy: valid input returns non-null, no exception, same answer when called twice, no change to any shared state.
3. A policy that needs "24 hours ahead" must express it as a returned decision (a new `PolicyDecision` value agreed in the contract), not as an exception.
