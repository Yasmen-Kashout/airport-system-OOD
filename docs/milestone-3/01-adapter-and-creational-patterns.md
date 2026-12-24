# 01 — Adapter, Creational & Decorator Patterns

**Milestone 3 · Deliverable 3.1** · Team: Sana Rizgar, Yasmen Ahmad

**Status:** the composition root is **implemented**. The Adapter and the Decorator are **design only** (not in the code yet).

## 1. Where the code is today

| Item | In the code |
|---|---|
| Tier | Passed by the caller in `AssignmentRequest` |
| Notification | `NotificationSender`, implemented by `ConsoleNotificationSender` |
| Storage | `AssignmentStore`, implemented by `InMemoryAssignmentStore` |
| Wiring | `AirportApp` |

## 2. Adapter (planned)

**Problem.** The tier really comes from the airline registry, a legacy system with its own text format. Today a caller can claim Priority.

**Solution.** The coordinator asks an `ActorDirectory` for the tier. `LegacyDirectoryAdapter` translates the registry text.

```mermaid
classDiagram
    class GateAssignmentCoordinator
    class ActorDirectory {
        <<interface>>
        +findTier(airlineCode) Optional~AirlineTier~
    }
    class LegacyDirectoryAdapter
    class LegacyRegistry {
        <<interface>>
        +lookup(airlineCode) String
    }
    GateAssignmentCoordinator --> ActorDirectory
    ActorDirectory <|.. LegacyDirectoryAdapter
    LegacyDirectoryAdapter --> LegacyRegistry
```

**Failure rules.** A lookup that cannot be trusted refuses the request. The adapter never guesses a tier.

| Registry answer | Outcome |
|---|---|
| `AL1;S` or `AL1;P` | Standard or Priority; the normal checks continue |
| Empty text | `UNKNOWN_AIRLINE` |
| Any other text | `UNRECOGNISED_RECORD` |
| No reply within 2 seconds | `DIRECTORY_UNAVAILABLE` |

Nothing is stored or sent for the last three rows.

**Assumptions to confirm.** A-6: 2-second timeout, one attempt. A-7: the format above. A-8: this design gives a tier per airline, but A-1 (Milestone 1) describes Priority by flight type.

## 3. Decorator (planned)

**Problem.** There is no record of whether a notice was sent or failed.

**Solution.** `AuditingNotificationSender` wraps the existing sender. The coordinator does not change.

```mermaid
classDiagram
    class NotificationSender {
        <<interface>>
        +send(notice)
    }
    class ConsoleNotificationSender
    class AuditingNotificationSender
    NotificationSender <|.. ConsoleNotificationSender
    NotificationSender <|.. AuditingNotificationSender
    AuditingNotificationSender o-- NotificationSender : wraps
```

It logs the attempt, calls the wrapped sender, logs the result and passes any `NotificationException` on. The Milestone 2 failure policy therefore stays the same.

## 4. Composition root (implemented)

`AirportApp` is the only application class that creates the parts:

```java
new GateAssignmentCoordinator(
        new InMemoryAssignmentStore(), new SystemClock(), new ConsoleNotificationSender(),
        Map.of(AirlineTier.STANDARD, new StandardPolicy(),
               AirlineTier.PRIORITY, new PriorityPolicy()));
```

## 5. Declined pattern: Abstract Factory

Each interface has one implementation, so a factory would add classes with no benefit. Revisit when a second storage family, such as a database, enters scope (CP-4, DN-01).

## 6. Planned tests

| ID | Test | Expected |
|---|---|---|
| AD-01 | Registry returns `AL1;P` | Priority |
| AD-02 | Registry returns empty text | `UNKNOWN_AIRLINE`, nothing stored |
| AD-03 | Registry returns `AL1;X` | `UNRECOGNISED_RECORD`, nothing stored |
| AD-04 | Registry times out | `DIRECTORY_UNAVAILABLE`, nothing stored |
| DE-01 | Sender succeeds | Attempt and success are logged |
| DE-02 | Sender fails | Attempt and failure are logged; assignment stays stored |
