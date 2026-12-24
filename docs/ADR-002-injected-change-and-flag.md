# ADR-002: Charter approval behind an admission gate and a flag

| Field | Value |
|---|---|
| Status | Proposed; not yet implemented |
| Deciders | Sana Rizgar, Yasmen Ahmad |
| Related | ADR-001; Milestone 4, documents 02 and 03 |

## Context

CR-01 adds charter operators who need a permit. The feature must be OFF by default. `GatePolicy` must stay free of input and output.

## Decision

The coordinator asks an `AdmissionGate` before the tier policy. `CharterApprovalGate` checks the flag first and then the permit register.

## Alternatives

| Option | Why not |
|---|---|
| Check inside `CharterPolicy` | Puts file reading into a policy |
| `if` block in the coordinator | Grows with every new tier |

## Consequences

Most of the change is new classes. The coordinator changes once. Charter requests depend on a permit file, and any problem with it refuses them.
