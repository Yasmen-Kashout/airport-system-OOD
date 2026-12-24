# 03 — Four-Layer Package Architecture & Dependency Matrix

**Milestone 3 · Deliverable 3.3** · Team: Sana Rizgar, Yasmen Ahmad

Status: draft for peer review. The decision and its trade-offs are recorded in ADR-001.

Base package: `airport.gate`. Source root: `src/main/java/airport/gate/`.

## 1. Package allocation

| Package | Classes and interfaces | Role |
|---|---|---|
| `ui` | `AirportConsole`, `AirportApp` (composition root) | Reads staff input and prints results. `AirportApp` wires everything. |
| `application` | `GateAssignmentCoordinator`, `AssignmentRequest`, `AssignmentConfirmation`, `ConfirmationOutcome`, `AvailabilityResult` | Use-case orchestration and the results returned to the UI |
| `domain` | Entities and values: `GateAssignment`, `TimePeriod`, `ActorRecord`, `GateNotice`, `Transition`. Enums: `AirlineTier`, `AssignmentStatus`, `PolicyDecision`, `TransitionOutcome`. Strategy: `GatePolicy`, `StandardPolicy`, `PriorityPolicy`. State: `AssignmentState`, `RequestedState`, `ConfirmedState`, `ActiveState`, `CompletedState`, `CancelledState`. Ports: `AssignmentStore`, `Clock`, `NotificationSender`, `ActorDirectory`. Errors: `NotificationException`, `DirectoryUnavailableException`, `CorruptDirectoryRecordException`. | Business rules and the ports the rules need. Imports nothing outside itself. |
| `infrastructure` | `InMemoryAssignmentStore`, `SystemClock`, `ConsoleNotificationSender`, `AuditingNotificationSender`, `AuditTrail`, `LegacyDirectoryAdapter`, `LegacyRegistryClient`, `DemoLegacyRegistry`, `RegistryTimeoutException` | Implementations of the domain ports and the legacy adapter |

The domain contains 25 types. The other packages contain 2, 5 and 9 types, giving 41 in total. These counts are used in section 5.

## 2. Package dependency diagram

```mermaid
flowchart TD
    subgraph pkgUi ["ui"]
        uiTypes["AirportConsole<br/>AirportApp (composition root)"]
    end
    subgraph pkgApp ["application"]
        appTypes["GateAssignmentCoordinator<br/>AssignmentRequest<br/>AssignmentConfirmation<br/>ConfirmationOutcome<br/>AvailabilityResult"]
    end
    subgraph pkgDomain ["domain"]
        domValues["GateAssignment, TimePeriod, ActorRecord, GateNotice, Transition<br/>AirlineTier, AssignmentStatus, PolicyDecision, TransitionOutcome"]
        domStrategy["GatePolicy, StandardPolicy, PriorityPolicy"]
        domState["AssignmentState, RequestedState, ConfirmedState,<br/>ActiveState, CompletedState, CancelledState"]
        domPorts["Ports: AssignmentStore, Clock, NotificationSender, ActorDirectory"]
        domErrors["NotificationException, DirectoryUnavailableException,<br/>CorruptDirectoryRecordException"]
    end
    subgraph pkgInfra ["infrastructure"]
        infraTypes["InMemoryAssignmentStore, SystemClock, ConsoleNotificationSender,<br/>AuditingNotificationSender, AuditTrail, LegacyDirectoryAdapter,<br/>LegacyRegistryClient, DemoLegacyRegistry, RegistryTimeoutException"]
    end
    pkgUi --> pkgApp
    pkgUi -. "AirportApp only" .-> pkgDomain
    pkgUi -. "AirportApp only" .-> pkgInfra
    pkgApp --> pkgDomain
    pkgInfra -->|implements ports| pkgDomain
```

Every arrow points toward the domain or toward `application`. Infrastructure depends on the domain's ports, which is the Dependency Inversion Principle applied. The domain depends on nothing outside itself.

## 3. Permitted-Dependency Matrix

Rows are the importing package. Columns are the imported package.

| Imports ↓ / Imported → | ui | application | domain | infrastructure |
|---|---|---|---|---|
| **ui** | own package | ✔ Allowed | ◐ AirportApp only | ◐ AirportApp only |
| **application** | ✘ Forbidden | own package | ✔ Allowed | ✘ Forbidden |
| **domain** | ✘ Forbidden | ✘ Forbidden | own package | ✘ Forbidden |
| **infrastructure** | ✘ Forbidden | ✘ Forbidden | ✔ Allowed | own package |

Legend: ✔ allowed. ✘ forbidden. ◐ allowed only in the composition root file `AirportApp.java`. Imports from `java.*` (for example `java.util` and `java.time`) are not restricted.

Two entries are worth explaining. `ui → infrastructure` is forbidden, except in `AirportApp`, because the composition root must construct the adapters. `infrastructure → application` is forbidden. An adapter that imported the coordinator would be depending on a use case, and that would reverse the intended direction.

## 4. Automated enforcement

The matrix is enforced by `scripts/check-layers.sh`. The script runs `grep` over the source tree and fails if any file contains an import that the matrix forbids. It is called from `scripts/check.sh`, so it runs locally and in CI, and a violation fails the build. Its exit codes are 0 for a pass, 1 for a forbidden import, and 2 for a missing source root or layer folder. Exit code 2 prevents a silent pass when the script is run from the wrong directory.

| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| LC-01 | Planted violation is caught | Create `src/main/java/airport/gate/domain/PlantedViolation.java` containing `import airport.gate.infrastructure.SystemClock;` | Run `bash scripts/check-layers.sh` | Exit 1. Output names `PlantedViolation.java`. Delete the file afterwards. |
| LC-02 | Composition root exemption holds | `ui/AirportApp.java` imports domain and infrastructure | Run the script | Exit 0 |
| LC-03 | Known limitation is documented | A domain file uses `airport.gate.infrastructure.SystemClock` as a fully qualified name, with no import | Run the script | Exit 0. Not caught. Reviewers must check for this in PR review (see 04). |
| LC-04 | Wrong working directory fails loudly | Run from a folder without `src/` | Run the script | Exit 2 with a message. Not a silent pass. |

The script checks imports, not usage. LC-03 is a known gap. A stronger check would use a Java dependency analyser (for example ArchUnit), and ADR-001 explains why we did not add one.

## 5. Package cohesion and coupling

### 5.1 Cohesion (what belongs together)

| Principle | Application to this design |
|---|---|
| **REP** (Reuse/Release Equivalence) | Each package is a unit of release. The domain (rules and ports) changes rarely and can be released alone. Infrastructure can be replaced without releasing the domain. |
| **CCP** (Common Closure) | Each change pressure from Milestone 2 (section 1) lands in one package. CP-3 (notification channel) and CP-4 (storage) touch `infrastructure` only. CP-1 (tier rules) touches `domain` and the policy map in `ui`. CP-2 (conflict rule) touches `domain` and `application`. |
| **CRP** (Common Reuse) | The coordinator's ports sit in the domain, so an adapter depends on the domain alone and not on the coordinator. The UI depends on the result types in `application`, not on domain internals. No package is forced to compile against code it does not use. |

### 5.2 Coupling (how packages depend on each other)

**ADP (Acyclic Dependencies).** The package graph has no cycle. The topological order is `domain`, then `infrastructure`, then `application`, then `ui`. Any edge from the domain outward would create a cycle, and the script forbids it.

**Metrics for SDP and SAP.** Ca is the number of packages that depend on this one. Ce is the number this one depends on. I = Ce / (Ca + Ce) is instability, where 0 is maximally stable. A is the share of top-level types that are abstract (interfaces). D = |A + I − 1| is the distance from the main sequence, where 0 is ideal.

| Package | Types | Abstract | Ca | Ce | I | A | D |
|---|---|---|---|---|---|---|---|
| `ui` | 2 | 0 | 0 | 3 | 1.00 | 0.00 | 0.00 |
| `application` | 5 | 0 | 1 | 1 | 0.50 | 0.00 | 0.50 |
| `domain` | 25 | 6 | 3 | 0 | 0.00 | 0.24 | 0.76 |
| `infrastructure` | 9 | 1 | 1 | 1 | 0.50 | 0.11 | 0.39 |

**SDP (Stable Dependencies).** Dependencies point toward lower instability. `ui` (I = 1.00) depends on `application` and `infrastructure` (I = 0.50), which depend on `domain` (I = 0.00). No dependency points toward a package that is less stable than the one importing it.

**SAP (Stable Abstractions).** The domain is the most stable package, and it is mostly concrete (A = 0.24). Its distance from the main sequence is D = 0.76, which puts it near the "zone of pain" that the metric describes. We accept this, for two reasons. The domain's concrete types are its value objects and rules: `TimePeriod`, `GateAssignment` and the policies. Milestone 2 deliberately declined to add an interface for `TimePeriod`, because there is only one correct overlap rule. Abstracting those types would add interfaces with a single implementation each. The metric measures the shape of the package, not its quality. The rule we actually depend on, that the domain imports nothing, is enforced by the script. The trade-off is recorded in ADR-001.

## 6. Entities and value objects

| Type | Kind | Identity or equality | Mutable? | Notes |
|---|---|---|---|---|
| `GateAssignment` | **Entity** | `assignmentId` | No. A transition returns a new instance with the same id. | Identity survives state changes (02, section 1.1). |
| `TimePeriod` | Value object | `start` and `end` | No | INV-1 enforced in the constructor. Overlap rule `[start, end)` lives here. |
| `ActorRecord` | Value object | `airlineCode` and `tier` | No | The domain's view of an airline, produced by the adapter. |
| `GateNotice` | Value object | All fields | No | Payload of a notification |
| `Transition` | Value object | `outcome` and `assignment` | No | Result of a lifecycle operation |
| `AssignmentRequest` | Value object (command input) | All fields | No | Input to the coordinator. Carries no tier. |
| `AssignmentConfirmation` | Value object (result) | All fields | No | Returned to the UI |
| Enums (`AirlineTier`, `AssignmentStatus`, `PolicyDecision`, `TransitionOutcome`, `ConfirmationOutcome`, `AvailabilityResult`) | Value objects | Constant | No | |
| Gate | Not a class | `gateId` string (assumption A-5) | n/a | Considered as an entity. Rejected for now, because no gate attributes exist beyond its ID. |
| Flight | Not modelled | `flightRef` string | n/a | Outside this milestone's scope. |

## 7. Ports and repository contract

### 7.1 Port inventory

| Port | Owner | Methods | Implemented by |
|---|---|---|---|
| `AssignmentStore` | domain | `save`, `findById`, `findByGate`, `findByAirline` | `InMemoryAssignmentStore` |
| `Clock` | domain | `now` | `SystemClock` (tests use a fixed clock) |
| `NotificationSender` | domain | `send` | `ConsoleNotificationSender`, wrapped by `AuditingNotificationSender` |
| `ActorDirectory` | domain | `findActor` | `LegacyDirectoryAdapter` (over `LegacyRegistryClient`) |

Each port is narrow. Every method is called by the coordinator, and none is there for future use. The store has four methods. `findById` was added in this milestone, because a transition must load the assignment it changes (01, section 0, C-4).

### 7.2 AssignmentStore contract

| Operation | Precondition | Postcondition | Returns |
|---|---|---|---|
| `save(a)` | `a` is not null | Stored copy with the same `assignmentId` is replaced, or added if absent. No other stored item changes. | Nothing |
| `findById(id)` | `id` is not blank | None | `Optional` of the current stored copy |
| `findByGate(gateId)` | `gateId` is not blank | None. Includes assignments in every state; the coordinator filters by `blocksGate()`. | Unmodifiable snapshot |
| `findByAirline(code)` | `code` is not blank | None | Unmodifiable snapshot |

**Invariant (Milestone 1, INV-5):** the store never returns its internal collection. Every result is a copy. The in-memory implementation returns `List.copyOf(...)`.

### 7.3 ActorDirectory contract

| Operation | Precondition | Postcondition |
|---|---|---|
| `findActor(code)` | `code` is not blank | Returns the record when the registry has a valid one. Returns empty when the airline is unknown. Throws `CorruptDirectoryRecordException` or `DirectoryUnavailableException` otherwise. It never returns a record with a guessed tier and has no side effects. |
