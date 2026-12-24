# Code Guide: how to run and explain the code

## Folders
| Folder | What it is |
|---|---|
| `before/` | Old code with the seven smells. Rebuilt from the smell report, for comparison. |
| `src/main/java/` | Fixed core code. |
| `src/test/java/` | Tests T-01 to T-12 and the policy contract check. |
| `scripts/test.sh` | Compiles the fixed code and runs the tests. |

## Run it (Java 17 or newer)
Tests:

    bash scripts/test.sh

Fixed app demo (after running the tests):

    java -cp build com.airport.gate.AirportApp

Old code bugs:

    javac -d build before/com/airport/legacy/*.java
    java -cp build com.airport.legacy.SmellDemo

## The seven smells
| Smell | In the old code | Fixed in | Say this |
|---|---|---|---|
| S-1 | `getAssignments()` returns the real list | `InMemoryAssignmentStore` | "Outside code only gets a copy, so it cannot wipe the schedule." |
| S-2 | Public fields | `GateAssignment` | "A record cannot change after it is created." |
| S-3 | End before start accepted | `TimePeriod` | "An invalid period cannot even be created." |
| S-4 | `<=` style overlap check | `TimePeriod.overlaps` | "The end time is not included, so back-to-back flights are allowed." |
| S-5 | Limits hard-coded in `if/else` | `StandardPolicy`, `PriorityPolicy` | "Each tier has its own class." |
| S-6 | Rules mixed with printing | `GateAssignmentCoordinator` | "The coordinator returns results and never prints." |
| S-7 | Returns `true` / `false` | `AssignmentConfirmation`, `AvailabilityResult` | "The caller knows why a request failed." |

## How one request works
1. `AirportApp` creates the parts and connects them.
2. `requestAssignment` checks the period, then that it is not in the past.
3. The tier's policy checks duration and quota.
4. The coordinator checks for a conflict on the same gate.
5. It saves the assignment, then sends the notice.
6. If the notice fails, the assignment stays and the caller is told.

## SOLID, in short
- **Single responsibility:** each class has one job.
- **Open/closed:** a new tier needs a new policy class, a new `AirlineTier` value and one line in `AirportApp`. The coordinator does not change.
- **Liskov:** every `GatePolicy` follows the same contract.
- **Interface segregation:** `Clock`, `AssignmentStore` and `NotificationSender` are small.
- **Dependency inversion:** the coordinator depends on interfaces, so tests can use a fixed clock.

## Choices to know about
- "Active" assignment means one that has not ended yet. The documents do not define it.
- `GateAssignment` also stores `airlineCode`, which is needed for the airline quota.
- Not included: releasing a gate, the gate agent view, a database, and safe use by several users at once.

## Note on the design documents
`docs/milestone-2/01` says adding a tier means a new class and one map entry. In Java with an enum, you also add the enum value. Mention this or correct the sentence.
