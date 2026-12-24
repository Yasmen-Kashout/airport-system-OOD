# 01 — Legacy Characterisation, Seam & Safe Refactoring

**Milestone 4 · Deliverable 4.1** · Team: Sana Rizgar, Yasmen Ahmad

**Status:** **implemented.** The legacy code is `before/com/airport/legacy/`, rebuilt from the smell report (`docs/00-existing-system-and-smells.pdf`). The refactored code is `src/`.

## 1. Smells and hidden dependencies

| ID | Smell | Fix |
|---|---|---|
| S-1 | Internal list is returned | `InMemoryAssignmentStore` returns copies |
| S-2 | Public mutable fields | Immutable `GateAssignment` |
| S-3 | No period check | `TimePeriod` |
| S-4 | Wrong overlap check | `TimePeriod.overlaps` |
| S-5 | Hard-coded limits | `GatePolicy` classes |
| S-6 | Rules mixed with printing | Coordinator returns results |
| S-7 | `true` / `false` outcomes | `AssignmentConfirmation`, `AvailabilityResult` |

The hidden dependency in the old code is `System.out`.

## 2. Characterisation of the old behaviour

Recorded by running the old class before writing this table. `SmellDemo` in the repository repeats the S-1 to S-4 cases.

| ID | Input | Old result |
|---|---|---|
| C-01 | Standard, 180 minutes | `true` |
| C-02 | Standard, 181 minutes | `false` |
| C-03 | Fourth Standard assignment for one airline | `false` |
| C-04 | Tier written `standard`, 200 minutes | `true` |
| C-05 | Overlap on the same gate | `false` |
| C-06 | Back-to-back on the same gate | `false` (bug S-4) |
| C-07 | Zero-length period | `true` (bug S-3) |

C-04 is a further defect: any tier text other than `STANDARD` gets Priority limits. The new `AirlineTier` enum removes it.

## 3. Seam

The new coordinator receives `Clock`, `AssignmentStore`, `NotificationSender` and the policies through its constructor. Tests replace them without editing the coordinator.

```mermaid
classDiagram
    GateAssignmentCoordinator --> AssignmentStore
    GateAssignmentCoordinator --> Clock
    GateAssignmentCoordinator --> NotificationSender
    GateAssignmentCoordinator --> GatePolicy
```

## 4. Behaviour changes

| Change | Reason |
|---|---|
| Invalid periods are refused | S-3 |
| Back-to-back assignments are accepted | S-4 |
| Unknown tier text is no longer possible | C-04 |
| Past start times are refused | Sprint 1 rule (Milestone 2) |
| Only assignments that have not ended count toward the quota | Team choice; to confirm |
| A notice is sent, and its failure is reported | Sprint 1 policy (Milestone 2) |

The first two are fixes allowed by the smell report. The others go beyond a pure refactoring.

## 5. How to run

    bash scripts/test.sh
    javac -d build before/com/airport/legacy/*.java
    java -cp build com.airport.legacy.SmellDemo
