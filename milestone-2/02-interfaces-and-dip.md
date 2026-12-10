# 02 — Interface Segregation, Dependency Inversion & Composition Root

**Milestone 2 · Sprint 1 · Owner:** Yasmen Ahmad (OO Model Lead) · **Depends on:** doc 01 (class names, outcomes, invariants)

## 1. Client-Owned Interfaces (Sections 6.1–6.2)

Each interface is named for, and shaped by, the one client that uses it. It contains only the methods that client calls.

| Interface | Client that owns it | Methods | Implemented by |
|---|---|---|---|
| `GateScheduleReader` | `GateAvailabilityChecker`, `GateBookingCoordinator` | `assignmentsForGate(gateId)`: unmodifiable copy of the gate's assignments | `InMemoryScheduleStore` (the Fake in tests) |
| `AirlineScheduleReader` | `GateBookingCoordinator` | `assignmentsForAirline(airlineCode)`: unmodifiable copy of the airline's assignments across all gates | `InMemoryScheduleStore` |
| `ScheduleWriter` | `GateBookingCoordinator` | `save(assignment)` | `InMemoryScheduleStore` |
| `BookingPolicy` | `GateBookingCoordinator` | `violation(period, airlineAssignments)`: optional outcome | `StandardBookingPolicy`, `PriorityBookingPolicy` |
| `NotificationSender` | `GateBookingCoordinator` | `send(notice)`: declares `NotificationFailedException` | `ConsoleNotificationSender` (MVP); a spy and a fault double in tests |
| `TimeSource` | `GateBookingCoordinator` | `now()`: local date-time | `SystemTimeSource` (wraps the system clock); a fixed stub in tests |

The payload of `NotificationSender.send` is a `GateAssignmentNotice`, which carries the flight reference, gate ID, start, and end. It names no airline and no tier, because the receiver of a gate notice does not need them.

The availability checker depends on `GateScheduleReader` and nothing else. It has no reference to a writer, a clock, a notifier, or a policy.

## 2. Narrow Interfaces Against a Fat Interface (Section 6.1)

**The fat alternative.** One `GateScheduleRepository` interface offers `assignmentsForGate`, `assignmentsForAirline`, `findAll`, `save`, `update`, `delete`, `clearAll`, and `count`. A developer might write this first, "to be ready for later stories".

**Why it fails here:**
- **Unneeded dependencies.** The availability checker would depend on `save`, `update`, `delete`, and `clearAll`. A change to the signature of `delete` would force changes and retests in the availability code, though it never deletes anything.
- **Test burden and hidden writes.** A test double for the checker would need eight methods. A lazy double that accepts every call would silently allow writes and hide violations of INV-6.
- **Invariant by discipline.** The checker's type would permit a write. The rule "an enquiry never changes state" would then depend on code review alone.

**The narrow design.** The checker's type offers one read method. It cannot write, cannot read by airline, and cannot see the time. INV-6 and INV-9 are enforced by the compiler.

**Clock.** The standard `java.time.Clock` exposes the zone, the instant, the millisecond count, and a way to produce a changed copy. The coordinator needs one answer: what time is it now. `TimeSource.now()` is the narrow version, and the system-clock adapter is the only place that knows about `Clock`.

**Notification.** A fat `NotificationService` would offer send, batch send, retry, template rendering, channel status, and subscription management. The coordinator needs one call. `NotificationSender.send(notice)` is the narrow version.

## 3. Who Calls What (Usage Matrix)

| Client | `assignmentsForGate` | `assignmentsForAirline` | `save` | `now` | `send` | `violation` |
|---|---|---|---|---|---|---|
| `GateAvailabilityChecker` | ✔ | | | | | |
| `GateBookingCoordinator` | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |

The matrix shows that each interface has a client that actually uses it, and that the availability checker uses one method. The coordinator is the only class that writes, so it is the only class that needs `save` and `send`.

## 4. Dependency Inversion (Section 6.4)

```mermaid
flowchart LR
    subgraph Domain["Domain: no I/O, no clock, no framework"]
        Checker["GateAvailabilityChecker"]
        Booking["GateBookingCoordinator"]
        Policies["StandardBookingPolicy, PriorityBookingPolicy"]
        Values["TimePeriod, GateAssignment"]
    end
    subgraph Abstractions["Client-owned interfaces"]
        GR["GateScheduleReader"]
        AR["AirlineScheduleReader"]
        SW["ScheduleWriter"]
        TS["TimeSource"]
        NS["NotificationSender"]
        BP["BookingPolicy"]
    end
    subgraph Adapters["Adapters: outside the domain"]
        Store["InMemoryScheduleStore"]
        Sys["SystemTimeSource"]
        Con["ConsoleNotificationSender"]
    end
    Checker --> GR
    Booking --> GR
    Booking --> AR
    Booking --> SW
    Booking --> TS
    Booking --> NS
    Booking --> BP
    Policies -.->|implements| BP
    Store -.->|implements| GR
    Store -.->|implements| AR
    Store -.->|implements| SW
    Sys -.->|implements| TS
    Con -.->|implements| NS
```

Every arrow from the domain points at an abstraction, and every adapter implements one. The domain never names an adapter. Only the Composition Root (section 6) names `InMemoryScheduleStore`, `SystemTimeSource`, and `ConsoleNotificationSender`. Reviewers check this on every pull request: an adapter name appearing in a domain class is a rejected change.

## 5. Notification Failure Policy (Sections 6.3)

A booking is stored first and the notice is sent second. The reason for this order: if the notice were sent first and the store write then failed, the flight would be told about a gate it does not hold.

| Question | Policy |
|---|---|
| What triggers the policy? | `NotificationSender.send` throws `NotificationFailedException` after the assignment has been stored. |
| Does the booking remain stored? | **Yes.** The flight needs the gate whether or not the message arrives. Removing the booking would free the gate for another flight while the crew still expects it. |
| Is there a compensating delete? | **No.** The Sprint 1 store has no transactions. A delete after a failed send would need its own failure handling, which is outside this milestone. |
| How many attempts are made? | **Exactly one.** The coordinator has no retry loop. Any retry is an adapter decorator added by a later story, with its own tests. |
| What does the caller get back? | Outcome `CONFIRMED_NOTIFICATION_FAILED`. `isConfirmed()` returns true. The assignment is present. The message names the booking and says the notice was not sent. No exception text or stack trace is passed on. |
| What if the sender throws an undeclared runtime exception? | It is **not caught**. An undeclared exception means the sender broke its contract by not declaring its failure, so it is treated as a defect. The booking is still stored, because the store write came first. The caller sees the error and must reconcile with a read-only enquiry. This is a known limitation. Revisit trigger: when a real channel adapter is written, the adapter gets its own contract tests. |
| Are rejected requests notified? | **Never.** INV-11. Tests T-10, T-11, T-14, T-16, and T-18 check this. |
| How many notices does a confirmed booking produce? | **Exactly one** (INV-12). Test T-09 checks this against the exact expected notice. |

## 6. Composition Root (Section 6.5)

The Composition Root is `GateAssignmentModule`. It is the only place where collaborators are created and connected. It contains no rules. It is the only class that names an adapter.

```mermaid
flowchart TD
    Root["Composition Root: GateAssignmentModule"]
    Root -->|creates| Store["InMemoryScheduleStore, one instance"]
    Root -->|creates| Clock["SystemTimeSource"]
    Root -->|creates| Notifier["ConsoleNotificationSender"]
    Root -->|creates| Std["StandardBookingPolicy"]
    Root -->|creates| Pri["PriorityBookingPolicy"]
    Std -->|entry STANDARD| PolicyMap["Policy map"]
    Pri -->|entry PRIORITY| PolicyMap
    Root -->|constructs| Checker["GateAvailabilityChecker"]
    Root -->|constructs| Booking["GateBookingCoordinator"]
    Store -->|as GateScheduleReader| Checker
    Store -->|as GateScheduleReader| Booking
    Store -->|as AirlineScheduleReader| Booking
    Store -->|as ScheduleWriter| Booking
    Clock -->|as TimeSource| Booking
    Notifier -->|as NotificationSender| Booking
    PolicyMap -->|as policies| Booking
```

**Wiring steps** (each row is one line of the root's construction sequence):

| Step | Created in the root | Injected into | Notes |
|---|---|---|---|
| 1 | `SystemTimeSource` | `GateBookingCoordinator` as `TimeSource` | The only object that touches the system clock. |
| 2 | `ConsoleNotificationSender` | `GateBookingCoordinator` as `NotificationSender` | Prints in the MVP. Another adapter can replace it later with no domain change. |
| 3 | `InMemoryScheduleStore`, one instance | `GateAvailabilityChecker` and `GateBookingCoordinator` as the readers; `GateBookingCoordinator` also as `ScheduleWriter` | One instance is essential. A booking must be visible to the next enquiry. Two instances would be a silent bug. |
| 4 | `StandardBookingPolicy` and `PriorityBookingPolicy` | The policy map | Each is created once and shared. |
| 5 | Policy map: `STANDARD` to the standard policy, `PRIORITY` to the priority policy | `GateBookingCoordinator` | Built once. The coordinator reads it and never edits it. |
| 6 | `GateAvailabilityChecker` | Returned to the caller | Read-only by type. |
| 7 | `GateBookingCoordinator` | Returned to the caller | Reads and writes. |

**Fail-fast rule (INV-13).** The `GateBookingCoordinator` constructor checks that the policy map has an entry for every `AirlineTier` value. If any entry is missing, construction fails. A misconfigured tier is therefore a start-up error, not a booking-time surprise.

**Wiring rules.** No static singletons. No service locator. No collaborator is created with `new` anywhere outside the Composition Root. Tests build the same graph with fakes and stubs in place of the adapters.
