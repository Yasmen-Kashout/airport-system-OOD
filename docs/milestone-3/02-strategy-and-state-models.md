# 02 — Strategy & State Lifecycle Models

**Milestone 3 · Deliverable 3.2** · Team: Sana Rizgar, Yasmen Ahmad

**Status:** Strategy is **implemented**. State is **design only** (planned with US-03).

## 1. Strategy or State?

| Question | Strategy: tier rules | State: assignment lifecycle |
|---|---|---|
| What varies? | The rule that judges a request | The operations an assignment accepts |
| Chosen by | Airline tier | Current state |
| Changes during the object's life? | No | Yes |

## 2. Strategy (implemented)

```mermaid
classDiagram
    class GatePolicy {
        <<interface>>
        +evaluate(period, activeCount) PolicyDecision
    }
    GateAssignmentCoordinator --> GatePolicy : by tier
    GatePolicy <|.. StandardPolicy
    GatePolicy <|.. PriorityPolicy
```

| Policy | Active assignments | Longest period |
|---|---|---|
| `StandardPolicy` | 3 | 180 minutes |
| `PriorityPolicy` | 6 | 360 minutes |

Duration is checked before quota. "Active" means the assignment has not ended yet. A new tier needs a new policy class, a new `AirlineTier` value and one entry in `AirportApp`.

## 3. State (planned)

`GateAssignment` is an immutable record with no state today. The design adds an ID and a state. A change of state saves a new copy.

```mermaid
stateDiagram-v2
    [*] --> Confirmed
    Confirmed --> Active : checkIn
    Active --> Completed : complete
    Confirmed --> Cancelled : cancel
    Completed --> [*]
    Cancelled --> [*]
```

| Current state | checkIn | complete | cancel | Blocks the gate? |
|---|---|---|---|---|
| Confirmed | Active | Rejected | Cancelled | Yes |
| Active | Rejected | Completed | Rejected | Yes |
| Completed | Rejected | Rejected | Rejected | No |
| Cancelled | Rejected | Rejected | Rejected | No |

A rejected operation changes nothing. Only Confirmed and Active assignments will count for conflicts and quotas. A separate Requested state is not needed, because a request is confirmed or refused in one call.

## 4. Planned tests

| ID | Test | Expected |
|---|---|---|
| ST-01 | Cancel a Confirmed assignment | Cancelled; the gate is free |
| ST-02 | Cancel an Active assignment | Rejected; still Active |
| ST-03 | Any operation on a Completed or Cancelled assignment | Rejected; no change |

## 5. Observer and Command

Not used. There is only one notification recipient, and requests are handled immediately.
