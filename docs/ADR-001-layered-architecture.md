# ADR-001: Four-layer packages with domain-owned interfaces

| Field | Value |
|---|---|
| Status | Proposed; not yet implemented |
| Deciders | Sana Rizgar, Yasmen Ahmad |
| Related | `docs/milestone-3/03-layered-package-architecture.md` |

## Context

Storage and notification are expected to change. The code has interfaces for them, but all classes share one package, so nothing enforces the direction of dependencies. The project uses plain Java (C-1).

## Decision

Split into `ui`, `application`, `domain` and `infrastructure`. The domain owns the interfaces. Only `AirportApp` crosses the boundaries.

## Alternatives

| Option | Why not |
|---|---|
| Keep one package | Direction depends only on reviewers |
| Separate build modules | Too much setup for two people |

## Consequences

Business rules stay testable without infrastructure, and storage or notification changes stay in one place. The cost is more packages, more public types and a check script to maintain.
