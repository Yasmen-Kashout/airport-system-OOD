# 03 — Four-Layer Package Architecture & Dependency Matrix

**Milestone 3 · Deliverable 3.3** · Team: Sana Rizgar, Yasmen Ahmad

**Status:** **design only.** All classes are in one package today, `com.airport.gate`. The decision is recorded in ADR-001.

## 1. Planned allocation of the current classes

| Package | Classes |
|---|---|
| `ui` | `AirportApp` |
| `application` | `GateAssignmentCoordinator`, `AssignmentRequest`, `AssignmentConfirmation`, `AvailabilityResult` |
| `domain` | `GateAssignment`, `TimePeriod`, `AirlineTier`, `GateNotice`, `Text`, `GatePolicy`, `StandardPolicy`, `PriorityPolicy`, `PolicyDecision`, `AssignmentStore`, `Clock`, `NotificationSender`, `NotificationException` |
| `infrastructure` | `InMemoryAssignmentStore`, `SystemClock`, `ConsoleNotificationSender` |

## 2. Package diagram

```mermaid
flowchart TD
    ui --> application
    application --> domain
    infrastructure --> domain
    ui -. AirportApp only .-> domain
    ui -. AirportApp only .-> infrastructure
```

## 3. Permitted dependencies

| Package | May import |
|---|---|
| `ui` | `application`; `AirportApp` may also import `domain` and `infrastructure` |
| `application` | `domain` |
| `domain` | No other project package |
| `infrastructure` | `domain` |

The split will need some classes and methods to become public, for example `Text` and `AssignmentConfirmation.rejected`.

## 4. Enforcement (planned)

A script, `scripts/check-layers.sh`, will fail the build on a forbidden import.

## 5. Cohesion and coupling

Changes to storage or notification stay in `infrastructure`. Changes to tier rules stay in `domain`, plus one line in `AirportApp`. The package graph has no cycle.

## 6. Entity, value objects and repository contract

| Type | Kind |
|---|---|
| `GateAssignment` | Immutable record; becomes an entity when it gets an ID (02, section 3) |
| `TimePeriod` | Value object, half-open `[start, end)` |
| `AssignmentRequest`, `AssignmentConfirmation`, `GateNotice` | Value objects |

| `AssignmentStore` operation | Result |
|---|---|
| `save(assignment)` | Adds one assignment |
| `findByGate(gateId)` | Unmodifiable list |
| `findByAirline(airlineCode)` | Unmodifiable list |
