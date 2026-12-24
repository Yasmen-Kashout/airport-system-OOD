# 04 — Sprint 3 Review, PR Review Records & Retrospective

**Milestone 4 · Deliverable 4.4** · Team: Sana Rizgar, Yasmen Ahmad

## 1. Status

| Item | Result |
|---|---|
| 4.1 Legacy code, characterisation and refactoring | Done |
| 4.2 CR-01 change impact | Designed; no flow values, because dates were not recorded |
| 4.3 Pipeline | Compile and tests run in CI; CR-01 tests and flag are planned |
| 4.4 ADR-002 and this file | Written; awaiting review |

## 2. Capacity

Actual hours were not recorded for this sprint.

## 3. Pull request reviews

No Milestone 4 pull request has been reviewed yet. The next PRs use the checklist in Milestone 3, document 04, section 3.

## 4. Retrospective

| Category | Observation | Evidence | Action |
|---|---|---|---|
| Went well | The old bugs can be shown and run | `SmellDemo` | Use it in the demo |
| Went well | Injected clock and sender make tests repeatable | `GateAssignmentChecks` | Keep constructor injection |
| To improve | No board dates, so no flow metrics | `02`, section 1 | Record card dates (Sana) |
| To improve | No review of the code upload | Commit history | Branch and PR for each change (Yasmen) |

## 5. Demo outline

1. Show the old code and run `SmellDemo`.
2. Run `bash scripts/test.sh`.
3. Show the CI run on GitHub.
4. Explain the CR-01 design and the flag.
