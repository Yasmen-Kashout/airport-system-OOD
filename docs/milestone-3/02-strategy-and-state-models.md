# 02 — Strategy & State Lifecycle Models

**Milestone 3 · Deliverable 3.2** · Team: Sana Rizgar, Yasmen Ahmad

Status: draft for peer review. Builds on 01 (adapter and new outcomes) and on Milestone 2 (`GatePolicy`, `TimePeriod`, `AssignmentStore`).

## 1. Variation pressure: Strategy versus State

| Question | Strategy: tier policies | State: assignment lifecycle |
|---|---|---|
| What varies? | The rule that judges a request, chosen by tier | The operations an assignment accepts, chosen by lifecycle stage |
| What selects the variant? | The airline's tier, resolved once per request | The assignment's current state, updated after every transition |
| Does the choice change over one object's life? | No. A request is judged by one policy from start to finish. | Yes. The same object responds differently after each transition. |
| Who calls the variant? | The coordinator, through `GatePolicy.evaluate` | The caller, through `confirm`, `checkIn`, `complete` and `cancel` |
| Smell if we chose wrong | `if (tier == STANDARD) ... else ...` inside the coordinator | `if (status == CONFIRMED && !cancelled && ...)` checks scattered across callers |

Tier rules are a Strategy because the variation is in the algorithm, and the algorithm is selected from an input that stays fixed for the life of a request. Adding a Government tier means one new policy class and one map entry (Milestone 2, section 2). The lifecycle is a State because the variation is in the object's behaviour over time. The same assignment accepts `checkIn` after it is confirmed and rejects it after it is completed. Modelling the lifecycle as a Strategy would force the coordinator to pick a policy for every operation from a status field. That rebuilds the conditional cascade that LO4 asks us to remove.

### 1.1 Copy-on-transition

`GateAssignment` stays immutable (Milestone 1, INV-4). A transition does not change the object. It returns a `Transition` that holds either a new `GateAssignment` in the next state, or the same instance when the transition is illegal.

Two consequences follow. A rejected operation cannot leave a half-changed object, and tests can prove this with `assertSame`. The cost is that a caller holding an old copy sees the old state. The coordinator therefore always re-reads by `assignmentId` before acting on a stored assignment.

## 2. Lifecycle states and the blocking rule

| State | Meaning | Blocks the gate? | Reached by |
|---|---|---|---|
| Requested | Submitted but not yet confirmed | No | Created by the coordinator. In the synchronous path it exists only inside one call. It is stored only if deferred processing is adopted (section 7). |
| Confirmed | The gate is reserved for the flight | **Yes** | `confirm` from Requested |
| Active | The flight has checked in and is using the gate | **Yes** | `checkIn` from Confirmed |
| Completed | The flight has departed. Terminal. | No | `complete` from Active |
| Cancelled | The reservation was released or withdrawn. Terminal. | No | `cancel` from Requested or Confirmed (release, US-03) |

This refines Milestone 1, INV-2: **two blocking assignments for the same gate never overlap under `[start, end)`.** The availability enquiry (US-02) and the quota (US-05) count blocking assignments only.

## 3. UML class diagram: State context and implementations

```mermaid
classDiagram
    class GateAssignment {
        -String assignmentId
        -String flightRef
        -String gateId
        -String airlineCode
        -TimePeriod period
        -AssignmentState state
        +confirm() Transition
        +checkIn() Transition
        +complete() Transition
        +cancel() Transition
        +blocksGate() boolean
        +status() AssignmentStatus
        ~moveTo(next AssignmentState) Transition
    }
    class AssignmentState {
        <<interface>>
        +confirm(a GateAssignment) Transition
        +checkIn(a GateAssignment) Transition
        +complete(a GateAssignment) Transition
        +cancel(a GateAssignment) Transition
        +blocksGate() boolean
        +status() AssignmentStatus
    }
    class RequestedState
    class ConfirmedState
    class ActiveState
    class CompletedState
    class CancelledState
    class Transition {
        <<record>>
        +TransitionOutcome outcome
        +GateAssignment assignment
    }
    AssignmentState <|.. RequestedState : implements
    AssignmentState <|.. ConfirmedState : implements
    AssignmentState <|.. ActiveState : implements
    AssignmentState <|.. CompletedState : implements
    AssignmentState <|.. CancelledState : implements
    GateAssignment --> AssignmentState : current state
    GateAssignment ..> Transition : returns
```

The public surface of `GateAssignment` has four operations. There is no `setStatus`, no setter and no public field. The only way to create a new state is the package-private `moveTo`.

## 4. Complete State Transition Table

Each cell gives the result of one operation on one current state. `→ X` means the transition is applied and the new state is X. `ILLEGAL` means the transition is rejected, the result is the same instance, and the state is unchanged.

| Current state | confirm | checkIn | complete | cancel | Blocks gate? |
|---|---|---|---|---|---|
| Requested | → Confirmed | ILLEGAL | ILLEGAL | → Cancelled | No |
| Confirmed | ILLEGAL | → Active | ILLEGAL | → Cancelled | Yes |
| Active | ILLEGAL | ILLEGAL | → Completed | ILLEGAL | Yes |
| Completed (terminal) | ILLEGAL | ILLEGAL | ILLEGAL | ILLEGAL | No |
| Cancelled (terminal) | ILLEGAL | ILLEGAL | ILLEGAL | ILLEGAL | No |

That is 5 states × 4 operations = 20 cells. Each cell has exactly one outcome.

**Guarantees, and where each is tested**

**No unrestricted setter.** The four operations are the only mutators. Test SX-01 checks this by reflection.

**Rejected actions leave the state unchanged.** An illegal result returns the same instance. The SI tests use `assertSame`.

**Terminal states reject further transitions.** The Completed and Cancelled rows are all ILLEGAL. Tests SI-07 and SI-08 cover all four operations for each terminal state.

**What the State does not guard.** The lifecycle rules do not check whether the gate is free. `confirm` cannot see the store. The coordinator performs the conflict check (INV-2) before it calls `confirm`. The State guards the lifecycle. The coordinator guards occupancy.

## 5. Implementation sketch

```java
final class ConfirmedState implements AssignmentState {
    static final ConfirmedState INSTANCE = new ConfirmedState();

    public Transition confirm(GateAssignment a)  { return Transition.illegal(a); }
    public Transition checkIn(GateAssignment a)  { return a.moveTo(ActiveState.INSTANCE); }
    public Transition complete(GateAssignment a) { return Transition.illegal(a); }
    public Transition cancel(GateAssignment a)   { return a.moveTo(CancelledState.INSTANCE); }

    public boolean blocksGate()      { return true; }
    public AssignmentStatus status() { return AssignmentStatus.CONFIRMED; }
}

public final class GateAssignment {
    private final String assignmentId;
    private final String flightRef;
    private final String gateId;
    private final String airlineCode;
    private final TimePeriod period;
    private final AssignmentState state;

    public Transition confirm()  { return state.confirm(this); }
    public Transition checkIn()  { return state.checkIn(this); }
    public Transition complete() { return state.complete(this); }
    public Transition cancel()   { return state.cancel(this); }

    public boolean blocksGate()      { return state.blocksGate(); }
    public AssignmentStatus status() { return state.status(); }

    Transition moveTo(AssignmentState next) {          // package-private
        return Transition.applied(new GateAssignment(assignmentId, flightRef, gateId, airlineCode, period, next));
    }
}
```

## 6. AAA test specifications

The fixture is a `GateAssignment` built in the named state. Each transition test is a single call on that object. For the store-level tests, the store is an `InMemoryAssignmentStore`.

### 6.1 Permitted transitions

| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| SP-01 | Requested → Confirmed | New assignment in Requested | `confirm()` | `APPLIED`; status CONFIRMED; blocks gate |
| SP-02 | Confirmed → Active | Assignment in Confirmed | `checkIn()` | `APPLIED`; status ACTIVE; blocks gate |
| SP-03 | Active → Completed | Assignment in Active | `complete()` | `APPLIED`; status COMPLETED; does not block gate |
| SP-04 | Confirmed → Cancelled (release) | Assignment in Confirmed | `cancel()` | `APPLIED`; status CANCELLED; does not block gate |
| SP-05 | Requested → Cancelled (withdraw) | Assignment in Requested | `cancel()` | `APPLIED`; status CANCELLED |

### 6.2 Illegal jumps and terminal states

| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| SI-01 | Skip confirmation | Assignment in Requested | `checkIn()` | `ILLEGAL`; `assertSame` original; status REQUESTED |
| SI-02 | Complete without check-in | Assignment in Requested | `complete()` | `ILLEGAL`; `assertSame` original |
| SI-03 | Complete without check-in, from Confirmed | Assignment in Confirmed | `complete()` | `ILLEGAL`; status CONFIRMED; still blocks gate |
| SI-04 | Confirm twice | Assignment in Confirmed | `confirm()` | `ILLEGAL`; `assertSame` original |
| SI-05 | Cancel a flight already at the gate | Assignment in Active | `cancel()` | `ILLEGAL`; status ACTIVE; still blocks gate |
| SI-06 | Confirm an active assignment | Assignment in Active | `confirm()` | `ILLEGAL`; `assertSame` original |
| SI-07 | Completed rejects everything | Assignment in Completed | Each of `confirm`, `checkIn`, `complete`, `cancel` (four runs) | Each `ILLEGAL`; `assertSame`; status COMPLETED |
| SI-08 | Cancelled rejects everything, including a second release | Assignment in Cancelled | Each of the four operations (four runs) | Each `ILLEGAL`; `assertSame`; status CANCELLED |

### 6.3 Structural and coordinator-level tests

| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| SX-01 | No public mutator exists | None | Reflection over `GateAssignment.class.getMethods()` and `getFields()` | No method named `set*` or `setStatus`; no public non-final field |
| SX-02 | Rejections never change the stored copy | Store holds a Completed assignment | Call each operation through the coordinator, then reload by id | Stored copy equals the original; each reply is `ILLEGAL` |
| SC-01 | Conflict is checked before confirm | Gate `G-A1` holds `FL-101` Confirmed `[10:00, 11:00)` | `requestAssignment` for `FL-202` `[10:30, 11:30)` | `GATE_CONFLICT`; store size unchanged; sender 0 calls |
| SC-02 | A released gate can be reused | `FL-101` Confirmed, then cancelled through the coordinator | `requestAssignment` for `FL-202` on the same window | `CONFIRMED` |
| SC-03 | An active assignment still blocks the gate | `FL-101` checked in (Active) on `G-A1` `[10:00, 11:00)` | `requestAssignment` for `FL-202` `[10:30, 11:30)` | `GATE_CONFLICT` |

Milestone 2 tests T-01 to T-12 remain valid. Their fixtures now use a fake `ActorDirectory` (airlines AL1, AL2 and AL3 are Standard, AL9 is Priority) because tier is no longer a request parameter (01, section 0, C-1).

## 7. Observer and Command: design note

Neither pattern is adopted in Sprint 2. Both were evaluated against the domain, and both carry risks that we record here.

| Pattern | Where it could fit | Partial-failure or stale-command risk | Decision |
|---|---|---|---|
| Observer | After a confirmation is stored, publish one `AssignmentConfirmed` event to several recipients: the display board, the gate agent view (US-04) and the notification sender. | **Partial failure.** If the second of three subscribers throws, the assignment is already stored as Confirmed and one display is stale. A retry that re-publishes to all three sends the first recipient a duplicate. Event ids and idempotent subscribers would be required. Synchronous delivery also makes the coordinator wait for its slowest subscriber. | Not adopted. There is only one recipient today, and `AuditingNotificationSender` covers it. Revisit when US-04 needs push updates to two or more recipients. |
| Command | A staff member submits a request for a window that will be confirmed later, for example in a 06:00 batch. The request becomes a `ConfirmAssignment` command holding an `assignmentId`, stored in Requested. | **Stale command.** Between submission and execution the gate may have been taken (the command must end as `GATE_CONFLICT`, not be retried blindly). The window may now be in the past (`PERIOD_IN_PAST`). The airline's tier may have changed in the registry, so staff must be told which tier was used. **Double execution.** A crash after `confirm` but before the command is marked done causes a second run. The State pattern protects this case: a second `confirm` on a Confirmed assignment returns `ILLEGAL` and books nothing twice. | Not adopted in Sprint 2. The synchronous path re-checks the gate at confirmation time, which gives the same guarantee within one process. Revisit when requests must be queued. The Requested state is already reserved for that path. |

Under DN-02 (single trusted caller, no concurrency control), the confirm-time check is only safe within one process. The concurrency decision is still open and is listed in 04.
