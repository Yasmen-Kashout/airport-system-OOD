# ADR-002: Isolate CR-01 approval checks behind an admission gate, released behind a default-OFF flag

| Field | Value |
|---|---|
| Status | Proposed. Becomes Accepted when the reviewer approves the pull request. |
| Date | [set on merge] |
| Deciders | Sana Rizgar, Yasmen Ahmad |
| Related | ADR-001 (layers and ports). Milestone 4 `01` (legacy seam), `02` (CR-01 change impact and footprint), `03` (boundary tests, journeys, flag, pipeline). Milestone 2 `01`, section 5 (the `GatePolicy` contract). |

## Context

Change request CR-01 arrives in Week 11, after the design is built. It adds a third airline category, Temporary Charter Operators. A charter airline may hold at most one active gate assignment of up to 60 minutes, and only if an active, non-expired charter permit covers that airline, that gate and the assignment's dates. The permits come from a file that the airport's charter office maintains. The feature must be switchable without a redeployment, and it must be OFF until it is released.

Four existing rules constrain the design. `GatePolicy` is stateless, pure and deterministic, with no I/O (Milestone 2, section 5). Lookups from outside the system fail closed (ADR-001). Dependencies point inward, and only the composition root crosses the outer boundary (ADR-001). Standard and Priority bookings must not change in any way.

## Decision

The approval check becomes an **admission gate**. `AdmissionGate` is a domain interface that the coordinator consults, in order, after the directory lookup and before the tier policy. The only implementation for now is `CharterApprovalGate`, which returns `ALLOWED` for every tier except `CHARTER`.

For a charter request, `CharterApprovalGate` acts in this order. It checks the feature flag first, through the `FeatureFlags` port. If the flag is OFF, it returns `CHARTER_DISABLED` without touching the permit register. If the flag is ON, it reads the permits for the airline and gate through the `PermitRegister` port, and it accepts the request only if one permit is ACTIVE and its validity window covers every day of the assignment. The window is checked against the local date of the start and, using half-open intervals, the last covered day.

The adapters are `FilePermitRegister`, which reads the TSV register and refuses the whole register if any line is malformed, truncated or has an impossible date, and `PropertiesFeatureFlags`, which reads `config/flags.properties` on every request, treats only the exact value `true` as ON, and treats a missing or unreadable file as OFF.

The tier is added as `CHARTER` to `AirlineTier`. The directory adapter maps category `C` to it. `CharterPolicy` is a new stateless `GatePolicy` that enforces the 60-minute cap and the single-active limit. It does no I/O.

## Alternatives considered

| Option | Summary | Why not chosen |
|---|---|---|
| A. Approval inside `CharterPolicy`, with the register injected | The policy checks permits itself | Breaks the stateless `GatePolicy` contract. The policy also does not receive the airline, gate or dates the check needs. Every future policy becomes a candidate for I/O. |
| B. An `if (tier == CHARTER)` block inside the coordinator | The use case checks permits directly | An intrusive conditional in the use case. Each future tier would add another branch, which is the conditional cascade Milestone 3 removed. |
| C. Approval inside the directory adapter, returned as part of `ActorRecord` | The adapter answers "approved" | The adapter does not know the gate or the dates. It would mix legacy translation with a business rule, and the permit register is a different external system. |
| D. Flag at the composition root: wire `CharterPolicy` only when ON | Changing the flag needs a restart | Rolling back needs a restart, which conflicts with the rollback requirement. The OFF path would also resolve `CHARTER` to no policy, causing a crash instead of a clean refusal. |
| **E. Chosen: admission gate with flag first, permit port, file adapter** | As described in Decision | Meets every constraint. The cost is listed under Consequences. |

## Consequences

### Benefits

CR-01 is absorbed mostly by addition. Ten domain types and three infrastructure classes are new. Six existing classes change by a few lines each, and the rest are untouched. The untouched claim is checkable with `git diff` (Milestone 4 `02`, section 8).

Standard and Priority bookings are not affected. Journey J-1 proves that the charter path is never entered for them.

Rollback is a configuration change that takes effect on the next request. Corrupted or missing permit data refuses charter requests and nothing else.

### Costs

The coordinator gains a loop over admission gates. That is a reviewed change to the use case, not a zero-touch extension.

Every charter request reads the permit file. That is acceptable while the register is small. If it stops being small, the register moves to a database (DN-01 revisit), and the port keeps its shape.

Four new outcomes (`CHARTER_DISABLED`, `NO_VALID_PERMIT`, `PERMIT_REGISTER_UNAVAILABLE`, `PERMIT_REGISTER_CORRUPT`) must be shown to staff. The console must show them, and the team checks that in review.

The flag is a permanent concept until it is retired, so it needs an owner and a retirement trigger (Milestone 4 `03`, section 4).

Risk R-1 remains. The legacy fee report charges unknown tiers the STANDARD rate (SD-01). If it runs over charter data before SD-01 is decided, charter overstays are mischarged. This ADR does not solve that, and it is listed as a go-live blocker.

Assumption A-8 (tier per airline or per flight) is still open. This design assumes per airline, which matches the per-airline quota. If the answer is per flight, the lookup key and the request change, and this ADR is revised.

## Verification

Boundary tests BC-01 to BC-17 run against the real file format and a real local HTTP server, so the adapters are checked as they actually behave, including malformed, truncated and byte-order-marked files and the 503 and timeout cases.

The end-to-end journeys J-1 to J-4b run through the real wiring, once with the flag OFF and once with it ON, in stage 4 of the pipeline. Rollback tests RB-01 to RB-03 check the flag switch.

The characterisation suite (Milestone 4 `01`) still passes. It shows that the legacy report and the Standard and Priority fee logic are unchanged.

The layer check passes unchanged. CR-01 adds no new package edges, and the new classes sit in the packages the matrix already allows.

The reviewer checks, in the pull request, that the group 1 classes show an empty `git diff --stat`, and that the total change in group 2 is under 25 lines.

## Revisit when

The register moves to a database (DN-01). A second flagged rule is added, which would justify a small flags catalogue instead of one file. The charter flag is retired. Or the review finds a case in which a charter booking is accepted without a valid permit.
