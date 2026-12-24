# 02 — Flow Metrics & Change-Impact Analysis (CR-01)

**Milestone 4 · Deliverable 4.2** · Team: Sana Rizgar, Yasmen Ahmad

## 1. Measures

| Measure | Definition |
|---|---|
| Lead time | Done minus created |
| Cycle time | Done minus started |
| Throughput | Items done per sprint |
| WIP | Items started and not done (limit: Building 2, Review 1) |
| Review wait | PR merged minus PR opened |

Dates for each item were not recorded on a board, so no values are reported. From the next sprint, the team records the created, started and done dates of each card on the day they happen.

**Two misuses to avoid.** Velocity used as a target makes estimates grow. Commit counts used as productivity reward many small commits, not finished work.

## 2. CR-01: Temporary Charter Operators (design only)

A third tier, `CHARTER`: at most one active assignment, at most 60 minutes, and only with a valid charter permit for that airline, gate and date. A feature flag, `charter.booking.enabled`, is OFF by default.

## 3. Impact on earlier assumptions

| Item | Effect |
|---|---|
| A-1 two tiers | Changes: three tiers |
| A-2 Standard and Priority limits | No change |
| A-3 no turnaround buffer | No change; still open |
| A-4 local time | No change; permit dates are local dates |
| `GatePolicy` has no input or output | No change, so the permit check goes outside the policy |
| Same-gate conflict rule | No change |

## 4. Change footprint

```mermaid
classDiagram
    GatePolicy <|.. CharterPolicy
    AdmissionGate <|.. CharterApprovalGate
    GateAssignmentCoordinator --> AdmissionGate
    CharterApprovalGate --> PermitRegister
    CharterApprovalGate --> FeatureFlags
```

| Group | Classes |
|---|---|
| New | `CharterPolicy`, `AdmissionGate`, `CharterApprovalGate`, `PermitRegister`, `FeatureFlags` and their file-based implementations |
| Small change | `AirlineTier`, `AssignmentConfirmation` (new outcomes), `GateAssignmentCoordinator`, `AirportApp` |
| No change | `TimePeriod`, `GateAssignment`, `StandardPolicy`, `PriorityPolicy`, `AssignmentStore`, `NotificationSender` |

## 5. New request order

Valid period → not in the past → charter permit (charter only) → tier policy → gate conflict → save → notify.

## 6. Risks

| Risk | Mitigation |
|---|---|
| Permit file is missing or damaged | Refuse charter requests only |
| Flag file is missing | Treat as OFF |
