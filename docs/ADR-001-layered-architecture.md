# ADR-001: Four-layer package architecture with domain-owned ports

| Field | Value |
|---|---|
| Status | Proposed. Becomes Accepted when the PR is approved by the reviewer. |
| Date | [set on merge] |
| Deciders | Sana Rizgar, Yasmen Ahmad |
| Related | `docs/milestone-3/01-adapter-and-creational-patterns.md` (adapter, Decorator), `02-strategy-and-state-models.md` (State, copy-on-transition), `03-layered-package-architecture.md` (matrix and metrics), M2-01 (change pressures CP-1 to CP-4) and M2-02 (ports and composition root) |

## Context

The gate-assignment system has three outside dependencies, and each one is expected to change. The airline registry is a legacy system whose format is not ours (CP in 01). The notification channel will change from console output to a display board or SMS (CP-3). The storage will change from memory to a database (CP-4, DN-01). Milestone 2 introduced ports and a composition root, but nothing enforced their direction. One careless import from the domain to the console or to the registry would silently break the rule that the business rules can be tested without I/O.

Constraints that shape the decision: plain Java with no frameworks (C-1); every change through a reviewed pull request (C-2); a two-person team with about 18 net hours per sprint, so any enforcement must be cheap to run and to maintain.

## Decision

The system is organised into four packages: `ui`, `application`, `domain` and `infrastructure`. The domain owns every outbound port: `AssignmentStore`, `Clock`, `NotificationSender` and `ActorDirectory`. The infrastructure package implements those ports and depends on the domain. The domain imports nothing outside itself, apart from the Java standard library.

Only `AirportApp`, the composition root in `ui`, may import across the outer boundary. It is the single named exception to the matrix in `03`, section 3.

The matrix is enforced by `scripts/check-layers.sh`, which runs from `scripts/check.sh` in CI. A forbidden import fails the build.

External failures are translated at the adapter. The legacy registry's raw strings, category codes and timeout types never leave `infrastructure`. The coordinator receives one `Optional` and two domain exceptions.

## Alternatives considered

| Option | Summary | Why not chosen |
|---|---|---|
| A. One flat package with interfaces | No packages. Interfaces exist, but direction is a convention. | Nothing stops the domain importing `ConsoleNotificationSender`. The rule would live only in reviewers' heads, and reviews cannot be relied on to catch every import. |
| B. Traditional top-down layers | `ui` → `application` → `domain` → persistence, with the domain calling storage directly. | The domain would depend on storage, so business rules could not be tested without it. This breaks Dependency Inversion, which Milestone 2 introduced. |
| C. Multi-module build, one module per layer | The compiler enforces direction because a module cannot import what it does not depend on. | Adds a second build configuration and module overhead for a two-person team in an 18-hour sprint. Revisit if the team grows. |
| D. ArchUnit rule tests | A Java library checks dependencies as JUnit tests. | Adds an external library, which C-1 discourages. A dependency-free script gives the same import check and runs in the same `check.sh` step. Revisit if the rule set grows beyond import checks. |
| **E. Chosen: four packages, domain-owned ports, script-checked matrix** | As described in Decision. | Meets the constraints at the lowest cost. Accepts the trade-offs listed under Consequences. |

## Consequences

### Benefits

The domain tests (`TimePeriod`, the policies, the State transitions and the AAA suite) run with no console, no clock and no legacy system. The clock is fixed, the store is a fake, and the directory is a stub.

A change to storage (CP-4), to the notification channel (CP-3) or to the legacy registry changes one package only. This follows the Common Closure Principle, as shown in `03`, section 5.

A forbidden import fails the build in CI rather than surfacing in a later review.

### Costs

**More types.** There are 41 top-level types, compared with about a dozen in Milestone 2. Each external dependency costs a port and an adapter.

**A named exception.** `AirportApp` must import across the boundary. The script excludes that one file by name. If another class needs the same exception, the rule must be changed in review, not by adding a file name silently.

**A textual check.** The script checks imports. A fully qualified name used without an import bypasses it (test LC-03). Reviewers must look for this in every pull request.

**A stable, concrete domain.** The domain has D = 0.76 on the distance metric, which places it near the zone of pain. We accept this. Its concrete types are value objects and rules that Milestone 2 chose not to abstract (M2-01, section 4). The cost is that a change to `TimePeriod` ripples to every package. The tests in `01` and `02` are the mitigation.

**Fail-closed availability.** When the airline registry is down, every Standard and Priority request is refused with `DIRECTORY_UNAVAILABLE`. Staff cannot assign gates until the registry answers. We accept this because a wrong tier is worse than a delay, and we will confirm the behaviour with airport IT (A-6).

**Partial audit.** The Decorator records notices but not assignments (01, section 2.4). FR-11 is only partly met until an assignment decorator exists.

**Open assumption.** Tier is per airline in this design, which conflicts with A-1 (per flight). The conflict is recorded as A-8 in `01`. The architecture does not change if the answer is per flight. The adapter's lookup key and the request would change.

## Verification

`scripts/check-layers.sh` runs in CI through `scripts/check.sh`. The test cases LC-01 to LC-04 in `03`, section 4, confirm that it catches a planted violation, allows the composition root, documents its known gap and fails loudly on a bad path.

The domain test suite runs without infrastructure, which shows the domain has no hidden dependency on the adapters.

Each pull request for a design change is checked by the reviewer against the matrix. The checklist is in `04`.

Revisit this decision if any of the following happens: a second storage family enters scope (CP-4); a second legacy system is integrated; the team grows beyond two members; or a review finds a violation that the script did not catch.
