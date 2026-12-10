# M2-02 — Interfaces (ISP), Dependency Inversion and Composition Root

## 1. Narrow Client-Owned Interfaces
The coordinator (the client) owns these interfaces. Each one has only the methods the coordinator actually calls.

| Interface | Methods | Why it is narrow |
|---|---|---|
| `NotificationSender` | `void send(GateNotice notice) throws NotificationException` | The coordinator only ever sends one notice; it does not care about channel, retries or formatting |
| `Clock` | `LocalDateTime now()` | The coordinator only needs "what time is it"; tests can fix the time |
| `AssignmentStore` | `void save(GateAssignment a)`<br>`List<GateAssignment> findByGate(String gateId)`<br>`List<GateAssignment> findByAirline(String airlineCode)` | Three operations cover every Sprint 1 need; no delete, no update, no reports |

**DIP:** the coordinator depends on these interfaces, not on `ConsoleNotificationSender`, `SystemClock` or `InMemoryAssignmentStore`. The implementations depend on the interfaces too, so the arrow points *toward* the domain.

## 2. Fat Interface Contrast
A tempting "fat" interface:

```
AirportServices
  sendEmail(), sendSms(), printToBoard(),
  saveAssignment(), deleteAssignment(), findFlights(), findPassengers(),
  now(), generateDailyReport()
```

Why it is a bad idea for the coordinator:
- It would depend on nine methods and call only three of them.
- A change to passenger search or reporting could force the coordinator to be recompiled and retested.
- A test double would have to implement all nine methods just to test one rule.

With narrow interfaces, a test of the coordinator needs only a tiny clock, a tiny store and a tiny sender.

## 3. Notification Failure Policy
Situation: the assignment was confirmed and saved, then `NotificationSender.send` throws `NotificationException`.

| Question | Decision |
|---|---|
| Does the assignment stay stored? | **Yes.** The gate is really reserved; the notice is only informational. No rollback. |
| How many attempts? | **Exactly one.** No hidden retries inside the coordinator. |
| What does the caller receive? | `AssignmentConfirmation` with outcome `CONFIRMED`, `notificationSent = false`, and the message "Gate G-A1 assigned to FL-202. Notification could not be sent." |
| What if the request was rejected? | The sender is **never** called (zero calls). |
| Which exceptions are caught? | Only `NotificationException`. Any other exception is a bug and is not hidden. |

Reason: staff must know the gate is reserved even if the display board is down, and they can decide to resend manually.

## 4. Composition Root
All collaborators are created and connected in **one place**, the application start-up class `AirportApp`. No other class uses `new` for a collaborator.

```mermaid
flowchart TD
    A[AirportApp - Composition Root] --> C1[SystemClock]
    A --> S1[InMemoryAssignmentStore]
    A --> N1[ConsoleNotificationSender]
    A --> P1[StandardPolicy]
    A --> P2[PriorityPolicy]
    P1 --> M[Policy map: STANDARD, PRIORITY]
    P2 --> M
    C1 --> G[GateAssignmentCoordinator]
    S1 --> G
    N1 --> G
    M --> G
```

Wiring order (constructor injection):
1. Create `SystemClock`.
2. Create `InMemoryAssignmentStore`.
3. Create `ConsoleNotificationSender`.
4. Create `StandardPolicy` and `PriorityPolicy`.
5. Put them in a map: `STANDARD → StandardPolicy`, `PRIORITY → PriorityPolicy`.
6. Create `GateAssignmentCoordinator(store, clock, sender, policyMap)`.
7. Hand the coordinator to the console adapter that reads staff input and prints results.

In tests, the same coordinator is created with `FixedClock`, `InMemoryAssignmentStore`, `RecordingNotificationSender` and the real or stub policies. Nothing inside the coordinator changes.
