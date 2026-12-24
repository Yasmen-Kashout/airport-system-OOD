# 02 — Flow Metrics & Change-Impact Analysis (CR-01)

**Milestone 4 · Deliverable 4.2** · Team: Sana Rizgar, Yasmen Ahmad

Status: draft for peer review. The flow metrics need your board history and PR timestamps, which are not in this bundle. Section 2 explains how to produce them. The CR-01 analysis and footprint are design work and are complete.

## 1. Measurement contract

The contract says exactly which event starts and ends each measure, so that two people measuring the same board get the same number.

| Event | Source | Recorded as |
|---|---|---|
| Created: card enters Backlog | Board history | `created_at` |
| Started: card moves to Building (an owner has pulled it) | Board history | `started_at` |
| PR opened | GitHub pull request | `pr_opened_at` |
| PR merged | GitHub pull request | `pr_merged_at` |
| Done: card moves to Done (DoD met, PR merged, Product Owner proxy accepted) | Board history | `done_at` |

| Measure | Definition | Interpretation |
|---|---|---|
| **Lead time** | Done minus Created | The wait the request experienced, including time in the queue |
| **Cycle time** | Done minus Started | The time the team spent working on the item |
| **Throughput** | Items reaching Done, per sprint | How much finished work the team delivers |
| **WIP** | Items started and not yet done, counted at the end of each day | Work in progress. Compared with the Kanban limit (Building 2 plus Review 1 = 3). |
| **Work-item age** | As of today minus Started, for items in progress | How long an open item has been waiting. Old items are often blocked. |
| **Review wait** | PR merged minus PR opened | How long a change waited for a reviewer |

Rules that keep the contract honest. Move the card on the day the event happens, not in a batch at the end of the sprint. Times are local time (assumption A-4). A reopened card keeps its original Started time and gets a comment explaining the reopening. An item split during a sprint gets one row per part.

## 2. Computation and results

The script `scripts/flow-metrics.py` computes the measures from the log `docs/milestone-4/metrics/work-items.csv`.

To produce the results, fill the CSV from the board and PR history, then run:

```
python3 scripts/flow-metrics.py --as-of 2026-12-24T17:00
```

Paste the output table below.

| Metric | Value | Sample |
|---|---|---|
| Lead time, days | [from script] | [n] |
| Cycle time, days | [from script] | [n] |
| PR review wait, days | [from script] | [n] |
| Throughput per sprint | [from script] | [items] |
| WIP, average per day | [from script] | [days] |
| WIP, peak (limit 3) | [from script] | [days over limit] |
| Open items and their age | [from script] | [list] |

The script rejects impossible timestamps, such as an item done before it started, and exits with an error until they are fixed. It was tested on a synthetic four-item log, whose results match hand calculations. That test data is not part of this submission.

**Interpreting the results.** Use this table to turn the numbers into decisions.

| If you see | It likely means | Action for Sprint 3 |
|---|---|---|
| Lead time much larger than cycle time | Items wait in Backlog or Ready longer than they are worked on | Take fewer items into Ready. Shorten the queue. |
| WIP above the limit on several days | Work is started faster than it is finished, and the Review limit is being bypassed | Enforce "stop starting, start finishing" |
| One item much older than the rest | The item is blocked | Find the blocker. The Scrum Master follows up. |
| Review wait is more than half of cycle time | Reviews are the bottleneck | Use the reviewer checklist and the 24-hour review rule |
| Points per sprint rising while throughput stays flat | Estimates are inflating | Compare estimates with actual cycle time |

Write one sentence for each row of the results table that you act on.

## 3. Two ways velocity or commit counts can be misused

**Velocity used as a performance target.** Once velocity becomes a target, estimates grow to meet it. A three-point story becomes a five-point story with no extra work. The number rises while delivery stays the same. Velocity is a planning tool for one team, measured against that team's own history. It should not be used to compare teams or to judge individuals.

**Commit or pull-request counts used as productivity.** A commit count rewards splitting work into many tiny commits. A pull-request count rewards opening changes that are approved without being read. That is why our PR evidence in 04 asks for specific review comments tied to the checklist. A count of approvals proves nothing about the quality of the review. Flow measures such as lead time and cycle time are harder to game than activity counts, because they depend on work actually finishing and being accepted.

## 4. CR-01 for this domain

The Milestone 4 specification gives CR-01 for three domains: clinic appointments, university facilities and fleet rental. Our domain is airport gate assignment, so the same change pattern is written for it here. **Confirm with the module leader that this is acceptable.**

**CR-01: third airline category, Temporary Charter Operators (tier `CHARTER`).**

| Element | Requirement |
|---|---|
| Limits | At most one active gate assignment per charter airline, and at most 60 minutes per assignment |
| Approval rule | Allowed only if an active, non-expired charter permit covers that airline, that gate, and every day of the assignment's window |
| Boundary 1 | File-based Charter Permit Register (TSV), owned by the airport's charter office |
| Boundary 2 | The Airline Registry returns category `C` for charter airlines (a change to the legacy registry, assumption A-9) |
| Rollout | Feature flag `charter.booking.enabled`, default OFF |

## 5. Change-impact analysis: assumptions from Milestones 1 to 3

Before any design change, each existing assumption was checked against CR-01. An assumption either holds, is revised, or is extended.

| ID | Assumption (source) | Status under CR-01 | Action |
|---|---|---|---|
| A-1 | Two tiers; Priority by flight type (M1) | **Revised.** Three tiers now. The flight-type question is still open (A-8). | Add `CHARTER`. Keep A-8 open. |
| A-2 | Standard 3 assignments and 180 min; Priority 6 and 360 (M1) | Holds | None |
| A-3 | No turnaround buffer (M1) | Holds. Still open. | None |
| A-4 | Local time, minute precision (M1) | Holds. Permit dates are local calendar dates, so the same rule applies. | Permit check uses the local date of the period's start and end |
| A-5 | Gate ID is a non-blank string (M1) | Holds. Permit matching on gate ID is exact and case-sensitive. | State this in the register specification |
| A-6 | Registry timeout 2 s, one attempt, no cache (M3) | Holds. Applies to the new HTTP directory client too. | Build the HTTP client with the same limits |
| A-7 | Legacy category is `S` or `P` (M3) | **Revised.** Add `C`. | One case in the adapter |
| A-8 | Tier per airline or per flight (M3) | Still open. CR-01 is per airline, which matches the per-airline quota. | Decide before go-live |
| DN-01 | In-memory storage (M1) | Holds for bookings. The permit register is a file read on each request: a second source of truth that the system does not own. | Read-only access. No revisit trigger fires yet. |
| DN-02 | Single trusted caller (M1) | Holds for writes. A reader can see a half-written file. The design fails closed in that case. | Boundary tests BC-08 and BC-11 |
| INV-2 | Blocking assignments never overlap (M3) | Holds. Charter assignments block the gate like any other. | None |
| INV-8 | Tier limits (M1) | **Extended** with the CHARTER limits | Unit tests for `CharterPolicy` |
| `GatePolicy` contract (M2-01, section 5) | Pure and deterministic; no I/O | Holds, and it forces the approval check out of the policy (section 6) | `CharterPolicy` must not read any file |
| Coordinator step order (M3 01, section 1.7) | Directory, then policy, then conflict | **Revised.** An admission gate step is inserted between directory and policy (section 7). | Updated flow |
| Notification failure policy (M2-02, section 3) | One attempt; outcome CONFIRMED with `notificationSent = false` | Holds | None |
| Composition-root exemption (ADR-001) | Only `AirportApp` crosses the outer boundary | Holds. CR-01 adds no new exemption. | None |
| Fail-closed lookups (ADR-001) | A registry that cannot be trusted refuses the request | **Extended** to the permit register and the flag file | ADR-002 |
| Legacy fee report (01, section 5) | Unknown tiers are charged the STANDARD rate (SD-01) | **Affected.** Charter overstays would be mischarged if this report runs. | Risk R-1 |

## 6. Why the approval check is not in the policy

The tempting design puts the approval check inside `CharterPolicy`. That is the wrong place, for three reasons. First, `GatePolicy` must be pure and deterministic (M2-01, section 5), and an approval check needs a file read. Second, the policy receives only the period and the active count. It does not receive the airline, the gate or the date window that the approval depends on. Third, a policy that does I/O makes every future policy a candidate for I/O, which breaks the contract that the contract tests rely on.

The design therefore adds a separate **admission gate**. The `AdmissionGate` interface is consulted by the coordinator before the policy runs. The `CharterApprovalGate` implements it. It checks the feature flag first, so a refused charter request never reads the permit file. Then it reads the permit register through the `PermitRegister` port, and it applies the date, status and window rules.

The directory adapter is also the wrong place. It knows the airline, but not the gate or the dates, and it belongs to a different external system.

## 7. Updated coordinator flow

| Step | Check | Outcome if it fails |
|---|---|---|
| 1 | Build `TimePeriod` (start before end) | `INVALID_PERIOD` |
| 2 | Start is not before `clock.now()` | `PERIOD_IN_PAST` |
| 3 | `directory.findActor(airlineCode)` | `UNKNOWN_AIRLINE`, `UNRECOGNISED_RECORD` or `DIRECTORY_UNAVAILABLE` |
| 4 | **Admission gates (new).** `CharterApprovalGate`: flag, then permit | `CHARTER_DISABLED`, `NO_VALID_PERMIT`, `PERMIT_REGISTER_UNAVAILABLE` or `PERMIT_REGISTER_CORRUPT` |
| 5 | Tier policy: duration cap, then airline quota | `DURATION_EXCEEDED` or `QUOTA_EXCEEDED` |
| 6 | No blocking assignment on the gate overlaps the period | `GATE_CONFLICT` |
| 7 | Create Requested, `confirm()`, `store.save` | Infrastructure fault; propagates |
| 8 | `sender.send(notice)` | `CONFIRMED` with `notificationSent = false` |

Standard and Priority requests pass step 4 with `ALLOWED` and never touch the flag file or the permit register. That is what journey J-1 in 03 checks.

## 8. Change footprint

The footprint sorts every class into one of three groups. Only the classes in group 3 are new. Group 2 changes by a few lines each. Group 1 is not touched at all.

```mermaid
classDiagram
    class TimePeriod
    class GateAssignment
    class GatePolicy
    class StandardPolicy
    class PriorityPolicy
    class AssignmentStore
    class NotificationSender
    class ActorDirectory
    class LegacyRegistryClient
    class AirportConsole
    class AirlineTier
    class ConfirmationOutcome
    class GateAssignmentCoordinator
    class LegacyDirectoryAdapter
    class DemoLegacyRegistry
    class AirportApp
    class CharterPolicy
    class AdmissionGate
    class CharterApprovalGate
    class PermitRegister
    class FeatureFlags
    class FilePermitRegister
    class PropertiesFeatureFlags
    class HttpLegacyRegistryClient
    GatePolicy <|.. StandardPolicy
    GatePolicy <|.. PriorityPolicy
    GatePolicy <|.. CharterPolicy
    AdmissionGate <|.. CharterApprovalGate
    CharterApprovalGate --> PermitRegister : reads permits
    CharterApprovalGate --> FeatureFlags : checks flag first
    FilePermitRegister ..|> PermitRegister
    PropertiesFeatureFlags ..|> FeatureFlags
    LegacyDirectoryAdapter ..|> ActorDirectory
    HttpLegacyRegistryClient ..|> LegacyRegistryClient
    GateAssignmentCoordinator --> AdmissionGate : consults in order
    GateAssignmentCoordinator --> GatePolicy : by tier
    AirportApp ..> GateAssignmentCoordinator : wires
    classDef untouched fill:#e6e6e6,stroke:#555,color:#000
    classDef changed fill:#fff1b8,stroke:#9a7b00,color:#000
    classDef added fill:#c8f2d0,stroke:#2e7d32,color:#000
    cssClass "TimePeriod,GateAssignment,GatePolicy,StandardPolicy,PriorityPolicy,AssignmentStore,NotificationSender,ActorDirectory,LegacyRegistryClient,AirportConsole" untouched
    cssClass "AirlineTier,ConfirmationOutcome,GateAssignmentCoordinator,LegacyDirectoryAdapter,DemoLegacyRegistry,AirportApp" changed
    cssClass "CharterPolicy,AdmissionGate,CharterApprovalGate,PermitRegister,FeatureFlags,FilePermitRegister,PropertiesFeatureFlags,HttpLegacyRegistryClient" added
```

**Group 1: untouched (no edit).** `TimePeriod`, `GateAssignment`, `GatePolicy`, `StandardPolicy`, `PriorityPolicy`, `PolicyDecision`, the State classes and `AssignmentState`, `Transition`, `TransitionOutcome`, `AssignmentStore`, `InMemoryAssignmentStore`, `Clock`, `SystemClock`, `NotificationSender` and its three implementations, `AuditTrail`, `ActorDirectory`, `ActorRecord`, the three domain exceptions, `LegacyRegistryClient`, `RegistryTimeoutException`, `AssignmentRequest`, `AssignmentConfirmation`, `AvailabilityResult`, and `AirportConsole`.

The claim is checkable. On the CR-01 branch, `git diff --stat main -- <paths in group 1>` must print nothing. If `AirportConsole` prints outcomes through a `switch` rather than by name, it moves to group 2, and the diff shows that.

**Group 2: changed by a few lines.** `AirlineTier` (one constant), `ConfirmationOutcome` (four constants), `GateAssignmentCoordinator` (one constructor parameter and a five-line loop over the admission gates), `LegacyDirectoryAdapter` (one `case "C"`), `DemoLegacyRegistry` (one record), and `AirportApp` (about eight lines of wiring). The pull request records the real count, and the target is under 25 changed lines in total for this group.

**Group 3: new.** In the domain: `CharterPolicy`, `AdmissionGate`, `AdmissionDecision`, `CharterApprovalGate`, `PermitRegister` (port), `PermitRecord`, `PermitStatus`, `FeatureFlags` (port), `PermitRegisterUnavailableException` and `PermitRegisterCorruptException`. In infrastructure: `FilePermitRegister`, `PropertiesFeatureFlags` and `HttpLegacyRegistryClient`. Plus the config file `config/flags.properties`.

No new package edges are added. Infrastructure still depends only on the domain, and the application package still depends only on the domain. So the Milestone 3 matrix and `check-layers.sh` are unchanged.

## 9. Risks

| ID | Risk | Mitigation |
|---|---|---|
| R-1 | The legacy fee report charges charter overstays at the STANDARD rate (SD-01) | Decide SD-01 before go-live. Until then, do not run the legacy report over charter data. |
| R-2 | The permit file is replaced while it is being read, and the read sees a partial file | Any malformed or truncated line refuses the whole register (BC-05, BC-11). The request fails closed. |
| R-3 | The registry does not return `C` yet | Charter airlines are reported as unrecognised, so every charter request is refused. This is safe, and the flag is still OFF. |
| R-4 | The flag file is missing or unreadable | Treated as OFF. |
| R-5 | A permit names an airline or gate that does not exist | It is never matched, so it has no effect. |
