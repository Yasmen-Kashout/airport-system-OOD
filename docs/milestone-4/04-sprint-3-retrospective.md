# 04 — Sprint 3 Review, PR Review Checklist & Retrospective

**Milestone 4 · Deliverable 4.4** · Team: Sana Rizgar, Yasmen Ahmad

## 1. Deliverables

| Item | Content |
|---|---|
| 4.1 Legacy characterisation and refactoring | The seven smells, the old behaviour, the seam and the behaviour changes |
| 4.2 Flow metrics and change impact | Measure definitions, CR-01 impact on assumptions and classes, and risks |
| 4.3 Boundary tests, flag and pipeline | Permit file test cases, flag rules, journeys and pipeline stages |
| 4.4 ADR-002 and retrospective | The admission gate decision and the sprint review |

## 2. Sprint 3 scope and capacity

The sprint covers the legacy code, the CR-01 change (charter operators), its tests and the pipeline.

| Member | Approximate hours |
|---|---|
| Sana Rizgar | 4 |
| Yasmen Ahmad | 3 |
| **Total** | **7** |

## 3. Pull request review checklist

- The documents use the same class names and rules as the code.
- `bash scripts/check.sh` and `bash scripts/test.sh` pass.
- The reviewer writes at least one specific comment, and the author answers it before merging.

## 4. Retrospective

| Category | Observation | Evidence | Action |
|---|---|---|---|
| Went well | The old bugs can be shown and run | `SmellDemo` | Use it in the demo |
| Went well | Injected clock and sender make tests repeatable | `GateAssignmentChecks` | Keep constructor injection |
| To improve | Flow metrics need card dates | `02`, section 1 | Record card dates (Sana) |
| Keep doing | Run the checks before sharing changes | `scripts/check.sh`, `scripts/test.sh` | Use a branch and a reviewed PR for each change (Yasmen) |

## 5. Demo outline

1. Show the old code and run `SmellDemo`.
2. Run `bash scripts/test.sh`.
3. Show the CI run on GitHub.
4. Explain the CR-01 design and the flag.
