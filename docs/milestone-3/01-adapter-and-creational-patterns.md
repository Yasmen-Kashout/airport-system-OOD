# 01 — Adapter, Creational & Decorator Patterns

**Milestone 3 · Deliverable 3.1** · Team: Sana Rizgar, Yasmen Ahmad · Repository: https://github.com/yasmen-med/airport-system-OOD

Status: draft for peer review. Items in [square brackets] are completed by the team.

## 0. Model changes since Milestone 2

Milestone 3 changes the Milestone 2 model in the places below. Each change is required by a pattern in this milestone. Reviewers can use this table to check what moved and why.

| # | Milestone 2 | Milestone 3 | Why |
|---|---|---|---|
| C-1 | `requestAssignment` accepts a caller-supplied `tier` | The tier is resolved from the airline's registry record through `ActorDirectory`. The caller cannot claim Priority. | Tier is an external fact. Letting staff supply it would bypass the policy. |
| C-2 | `GateAssignment` stores `tier` | Tier is not stored. It is resolved on every request. | Avoids a second copy of the tier that can go stale. |
| C-3 | `GateAssignment` has no identity and no lifecycle | Adds `assignmentId` and a `state`. Transitions return a new instance (see 02, section 1). | Identity must survive transitions. The State pattern needs a context. |
| C-4 | `AssignmentStore` has `save`, `findByGate`, `findByAirline`, and says "no update" | `save` inserts or replaces by `assignmentId`. Adds `findById`. | Transitions replace the stored copy. This deliberately reverses the Milestone 2 "no update" statement. |
| C-5 | Outcomes: CONFIRMED, GATE_CONFLICT, INVALID_PERIOD, PERIOD_IN_PAST, QUOTA_EXCEEDED, DURATION_EXCEEDED | Adds UNKNOWN_AIRLINE, UNRECOGNISED_RECORD, DIRECTORY_UNAVAILABLE | Adapter failures must reach the caller as named outcomes, not hidden fallbacks. |
| C-6 | INV-2 covers "active assignments" | INV-2 covers **blocking** assignments: those in Confirmed or Active | Requested holds no gate. Completed and Cancelled release it. |
| C-7 | The coordinator calls `NotificationSender` directly | The coordinator receives an `AuditingNotificationSender` (Decorator, section 2) | Audit (SRS FR-11) is added without changing the coordinator. |

The coordinator's notification failure policy from Milestone 2 (one attempt, outcome CONFIRMED, `notificationSent = false`) is unchanged.

## 1. Legacy Directory Adapter (Section 8.5)

### 1.1 Problem

The airport's Airline Registry is a legacy system. It holds each airline's tier and returns raw text records. It reports an unknown airline with an empty response, and it can time out. Its formats are not ours and must not shape the domain. Without an adapter, the coordinator would parse strings, handle timeouts and know the legacy vocabulary. The business rules could then not be tested without the registry running.

### 1.2 Assumptions added in this milestone

| ID | Assumption | Confirm with |
|---|---|---|
| A-6 | A registry lookup times out after 2 seconds. One attempt, no retry, no cache. | Airport IT, before Sprint 3 |
| A-7 | The legacy record format is `AIRLINE_CODE;CATEGORY`, where category is `S` (Standard) or `P` (Priority). An empty response means the airline is unknown. | Airport IT |
| A-8 | **Conflict with A-1.** A-1 defines Priority by flight type (medical, government, diverted). This design defines tier per airline, because the quotas in A-2 are per airline. Both cannot hold at once. | Product Owner, before the Sprint 2 review. If the answer is per flight, the lookup key and the request change. |

### 1.3 UML class diagram

```mermaid
classDiagram
    class GateAssignmentCoordinator {
        -AssignmentStore store
        -ActorDirectory directory
        -Clock clock
        -NotificationSender sender
        -Map~AirlineTier,GatePolicy~ policies
        +requestAssignment(request AssignmentRequest) AssignmentConfirmation
    }
    class ActorDirectory {
        <<interface>>
        +findActor(airlineCode String) Optional~ActorRecord~
    }
    class ActorRecord {
        <<record>>
        +String airlineCode
        +AirlineTier tier
    }
    class AirlineTier {
        <<enumeration>>
        STANDARD
        PRIORITY
    }
    class LegacyDirectoryAdapter {
        -LegacyRegistryClient registry
        +findActor(airlineCode String) Optional~ActorRecord~
        -parse(requested String, raw String) ActorRecord
    }
    class LegacyRegistryClient {
        <<interface>>
        +lookup(airlineCode String) String
    }
    class DirectoryUnavailableException
    class CorruptDirectoryRecordException
    class RegistryTimeoutException
    note for ActorDirectory "Domain-owned port"
    note for LegacyRegistryClient "External provider contract: the legacy registry's own interface, copied into infrastructure. Nothing else imports it."
    GateAssignmentCoordinator --> ActorDirectory : uses
    ActorDirectory ..> ActorRecord : returns
    ActorRecord --> AirlineTier
    ActorDirectory ..> DirectoryUnavailableException : throws
    ActorDirectory ..> CorruptDirectoryRecordException : throws
    LegacyDirectoryAdapter ..|> ActorDirectory : implements
    LegacyDirectoryAdapter --> LegacyRegistryClient : uses
    LegacyRegistryClient ..> RegistryTimeoutException : throws
```

The dependency arrows point inward. The adapter lives in `infrastructure` and depends on the domain port. The domain has no reference to `LegacyRegistryClient`, to the legacy record format, or to any timeout type.

### 1.4 Port contract

```java
public interface ActorDirectory {
    /** Empty if the airline is unknown. Never guesses a tier. */
    Optional<ActorRecord> findActor(String airlineCode)
            throws DirectoryUnavailableException, CorruptDirectoryRecordException;
}

public record ActorRecord(String airlineCode, AirlineTier tier) {
    public ActorRecord {
        if (airlineCode == null || airlineCode.isBlank()) throw new IllegalArgumentException("airlineCode");
        Objects.requireNonNull(tier, "tier");
    }
}
```

### 1.5 Adapter translation and failure contract

| # | Case | Raw value from the registry | Adapter action | Result passed to the domain | Outcome to the caller | Stored? | Notice sent? |
|---|---|---|---|---|---|---|---|
| 1 | Valid category code | `AL1;P` or `AL1;S` for requested `AL1` | Parses the category and checks that the code matches the request | `Optional.of(ActorRecord(AL1, PRIORITY))` or `STANDARD` | Continues to the policy and conflict checks | Only if every later check passes | Only if stored |
| 2 | Unknown actor | Empty string (the legacy convention for "not found") | Returns no record. Does not parse. | `Optional.empty()` | `UNKNOWN_AIRLINE` | No | No |
| 3 | Unrecognised or corrupted category | `AL1;X`, `AL1;p`, `AL1` (missing field), `AL1;P;EXTRA`, `AL2;P` returned for a request for `AL1`, or `null` | Refuses to guess. No default tier. | Throws `CorruptDirectoryRecordException` | `UNRECOGNISED_RECORD` | No | No |
| 4 | Provider outage or timeout | No reply within 2 s, or connection refused | One attempt. No retry. No cache. | Throws `DirectoryUnavailableException` with the cause kept | `DIRECTORY_UNAVAILABLE` | No | No |

Four rules apply to every row.

**Fail closed.** A lookup that cannot be trusted refuses the request. The adapter never falls back to STANDARD or PRIORITY. Falling back upward would give Priority rights to a bad record. Falling back downward would silently deny a real Priority flight.

**Strict codes.** `p` is not `P`. Case-folding would accept records the legacy system never meant to produce.

**No cache.** A cached tier could keep Priority after an airline is downgraded. Caching is a future decision and needs its own ADR.

**The adapter owns translation.** Legacy strings, category codes and timeout types never leave `infrastructure`. The coordinator sees one `Optional` and two domain exceptions.

### 1.6 Adapter implementation

```java
public final class LegacyDirectoryAdapter implements ActorDirectory {
    private final LegacyRegistryClient registry;

    public LegacyDirectoryAdapter(LegacyRegistryClient registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    @Override
    public Optional<ActorRecord> findActor(String airlineCode)
            throws DirectoryUnavailableException, CorruptDirectoryRecordException {
        String raw;
        try {
            raw = registry.lookup(airlineCode);
        } catch (RegistryTimeoutException e) {
            throw new DirectoryUnavailableException("Airline registry did not answer", e);
        }
        if (raw == null) {
            throw new CorruptDirectoryRecordException(airlineCode, "null response");
        }
        if (raw.isEmpty()) {
            return Optional.empty();                       // legacy convention: unknown airline
        }
        return Optional.of(parse(airlineCode, raw));
    }

    private static ActorRecord parse(String requested, String raw)
            throws CorruptDirectoryRecordException {
        String[] parts = raw.split(";", -1);
        if (parts.length != 2 || !parts[0].equals(requested)) {
            throw new CorruptDirectoryRecordException(requested, raw);
        }
        return switch (parts[1]) {
            case "S" -> new ActorRecord(requested, AirlineTier.STANDARD);
            case "P" -> new ActorRecord(requested, AirlineTier.PRIORITY);
            default  -> throw new CorruptDirectoryRecordException(requested, raw);
        };
    }
}
```

### 1.7 Where the lookup sits in the request flow

| Step | Check | If it fails |
|---|---|---|
| 1 | Build the `TimePeriod` (start before end) | `INVALID_PERIOD`. Nothing is read or stored. |
| 2 | The start is not before `clock.now()` | `PERIOD_IN_PAST` |
| 3 | `directory.findActor(airlineCode)` | Rows 2, 3 and 4 of section 1.5 |
| 4 | Tier policy: duration cap, then airline quota. The quota counts the airline's blocking assignments. | `DURATION_EXCEEDED` or `QUOTA_EXCEEDED` |
| 5 | No blocking assignment on the gate overlaps the period | `GATE_CONFLICT` |
| 6 | Create a Requested assignment, call `confirm()`, then `store.save` | Not expected. A failure here is an infrastructure fault and propagates. |
| 7 | `sender.send(notice)` | Outcome stays `CONFIRMED` with `notificationSent = false` |

Local checks run first, so the remote lookup happens only for well-formed requests. The directory is consulted before the policy because the policy needs the tier. The conflict check comes last before any write, so a refusal at any step stores nothing.

### 1.8 Adapter test specifications

Test doubles: `ScriptedLegacyRegistry` (a stub that returns a scripted raw string or throws `RegistryTimeoutException`), `InMemoryAssignmentStore` (a fake), and `RecordingNotificationSender` (a spy).

| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| AD-01 | Valid Priority record | Registry returns `AL1;P` | `findActor("AL1")` | Present; tier PRIORITY |
| AD-02 | Valid Standard record | Registry returns `AL1;S` | `findActor("AL1")` | Present; tier STANDARD |
| AD-03 | Unknown airline | Registry returns `""` | `findActor("AL7")` | `Optional.empty()`; no exception |
| AD-04 | Unrecognised category | Registry returns `AL1;X` | `findActor("AL1")` | `CorruptDirectoryRecordException` |
| AD-05 | Lowercase category | Registry returns `AL1;p` | `findActor("AL1")` | `CorruptDirectoryRecordException` |
| AD-06 | Missing or extra field | Registry returns `AL1`, then `AL1;P;EXTRA` (two runs) | `findActor("AL1")` | `CorruptDirectoryRecordException` both times |
| AD-07 | Record for a different airline | Registry returns `AL2;P` for request `AL1` | `findActor("AL1")` | `CorruptDirectoryRecordException` |
| AD-08 | Null response | Registry returns `null` | `findActor("AL1")` | `CorruptDirectoryRecordException` |
| AD-09 | Timeout | Registry throws `RegistryTimeoutException` | `findActor("AL1")` | `DirectoryUnavailableException`; cause preserved |
| AD-10 | Coordinator, outage | Directory throws `DirectoryUnavailableException`; valid request for `AL1` on `G-A1` | `requestAssignment` | `DIRECTORY_UNAVAILABLE`; store unchanged; sender called 0 times |
| AD-11 | Coordinator, corrupt record | Directory throws `CorruptDirectoryRecordException` | `requestAssignment` | `UNRECOGNISED_RECORD`; store unchanged; sender called 0 times |
| AD-12 | Coordinator, unknown airline | Directory returns empty | `requestAssignment` | `UNKNOWN_AIRLINE`; store unchanged; sender called 0 times |
| AD-13 | Invalid period never reaches the registry | Spy registry; request `[11:00, 10:00)` | `requestAssignment` | `INVALID_PERIOD`; registry called 0 times |

## 2. Decorator for Audited Notifications

### 2.1 Why this pattern

SRS FR-11 asks for audit history, and DN-01 recorded that none exists yet. Staff also need to know whether a notice was attempted and whether it failed. The coordinator should not learn about logging, because that would add a second reason to change it. A Decorator adds the audit trail around the existing sender. The coordinator and `ConsoleNotificationSender` stay unchanged.

### 2.2 Structure

```mermaid
classDiagram
    class NotificationSender {
        <<interface>>
        +send(notice GateNotice) void
    }
    class ConsoleNotificationSender {
        +send(notice GateNotice) void
    }
    class AuditingNotificationSender {
        -NotificationSender inner
        -AuditTrail trail
        +send(notice GateNotice) void
    }
    class AuditTrail {
        +write(event String) void
    }
    NotificationSender <|.. ConsoleNotificationSender : implements
    NotificationSender <|.. AuditingNotificationSender : implements
    AuditingNotificationSender o-- NotificationSender : wraps
    AuditingNotificationSender --> AuditTrail : writes to
```

### 2.3 Wrapper execution order

```mermaid
sequenceDiagram
    participant C as GateAssignmentCoordinator
    participant D as AuditingNotificationSender
    participant T as AuditTrail
    participant S as ConsoleNotificationSender
    C->>D: send(notice)
    D->>T: write NOTICE_ATTEMPTED
    D->>S: send(notice)
    alt inner send succeeds
        S-->>D: returns
        D->>T: write NOTICE_SENT
        D-->>C: returns normally
    else inner send fails
        S-->>D: throws NotificationException
        D->>T: write NOTICE_FAILED (reason)
        D-->>C: rethrows the same exception
    end
    Note over C: Coordinator catches NotificationException and sets notificationSent = false
```

The order is fixed. The attempt is recorded before the inner call, so an attempt is on record even if the inner call hangs or crashes. The outcome is recorded after it.

### 2.4 Rules

The decorator never swallows a `NotificationException`. It records NOTICE_FAILED and rethrows the same instance, so the coordinator's Milestone 2 failure policy still applies. If `AuditTrail.write` itself fails, the decorator writes a line to standard error and carries on. An audit failure must not change a confirmed reservation. This trade-off is recorded in ADR-001. The decorator is a **partial** audit because it covers notices, not assignments. A full assignment audit would be an `AuditingAssignmentStore` decorator, which is deferred.

### 2.5 Decorator test specifications

| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| DE-01 | Success order | Recording trail; inner sender that succeeds | `send(notice)` | Trail events are ATTEMPTED then SENT, in that order; inner called once |
| DE-02 | Failure is rethrown | Inner sender throws `NotificationException` | `send(notice)` | Trail events are ATTEMPTED then FAILED; the same exception instance reaches the caller |
| DE-03 | Audit failure is tolerated | Trail's `write` throws | `send(notice)` | Inner called once; no exception to the caller; one line on standard error |
| DE-04 | Coordinator unchanged | Auditing wrapper around a failing inner sender, used through the coordinator | Valid `requestAssignment` | `CONFIRMED`, `notificationSent = false`, assignment stored (Milestone 2 test T-12 still passes) |

## 3. Composition root

All wiring happens in one class. No other class uses `new` for a collaborator.

```java
// ui/AirportApp.java: the only class allowed to import domain and infrastructure
Clock clock = new SystemClock();
AssignmentStore store = new InMemoryAssignmentStore();
AuditTrail trail = new AuditTrail();
NotificationSender sender = new AuditingNotificationSender(new ConsoleNotificationSender(), trail);
ActorDirectory directory = new LegacyDirectoryAdapter(new DemoLegacyRegistry());
Map<AirlineTier, GatePolicy> policies = Map.of(
        AirlineTier.STANDARD, new StandardPolicy(),
        AirlineTier.PRIORITY, new PriorityPolicy());
GateAssignmentCoordinator coordinator =
        new GateAssignmentCoordinator(store, directory, clock, sender, policies);
new AirportConsole(coordinator).run();
```

`DemoLegacyRegistry` is a fixed table (`AL1;S`, `AL2;S`, `AL3;S`, `AL9;P`) that stands in for the legacy system until the real connection is scoped (A-7). Unknown codes return an empty string.

## 4. Declined pattern: Abstract Factory

**Decision: not used.**

Abstract Factory exists to create whole families of related products and switch them together, for example an in-memory family versus a database family. We have one implementation of each port and no second family in scope. Adding a factory interface, two concrete factories and product interfaces would create about six new types with no second implementation behind any of them. The composition root above already shows the whole object graph in about ten lines, which reviewers can read top to bottom.

An IoC container was also considered and rejected. Constraint C-1 rules out frameworks, and manual wiring keeps the dependency graph visible in review.

**Revisit trigger:** a second storage family, such as a database, enters scope (change pressure CP-4 in Milestone 2, section 1). That is also the DN-01 revisit trigger. At that point a factory would earn its place.
