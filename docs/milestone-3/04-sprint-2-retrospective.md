# 04 — Sprint 2 Review, PR Review Records & Retrospective

**Milestone 3 · Deliverable 3.4** · Team: Sana Rizgar, Yasmen Ahmad

## 1. Status

| Item | Result |
|---|---|
| Core code for US-02, US-01 and US-05 | Done; 12 AAA tests and 2 policy contract checks pass |
| US-03 Release an assignment | Not implemented; designed in 02, section 3 |
| US-04 Gate agent view | Partly: `assignmentsForGate` returns the data; there is no screen |
| Adapter, Decorator, layers | Designed, not implemented |

## 2. Capacity

Plan from Milestone 2: 22 hours available, 4 reserve, 18 net, about 15 allocated and 3 buffer. Actual hours for this sprint were not recorded.

## 3. Pull request reviews

Earlier reviews: [PR #1](https://github.com/yasmen-med/airport-system-OOD/pull/1), [PR #2](https://github.com/yasmen-med/airport-system-OOD/pull/2) and [PR #3](https://github.com/yasmen-med/airport-system-OOD/pull/3).

The code and the Milestone 3 and 4 files were first uploaded directly to `main`, so there is no review record for that upload.

**Reviewer checklist for the next PRs**
- Documents match the code, and planned work is marked as planned.
- `bash scripts/check.sh` and `bash scripts/test.sh` pass.
- At least one specific comment, answered by the author before merging.

## 4. Retrospective

| Category | Observation | Evidence | Action |
|---|---|---|---|
| Went well | The seven smells are fixed and tested | `bash scripts/test.sh` | Keep a test for every new rule |
| Went well | Earlier design gave clear names and test cases for the code | Milestone 2, documents 01 to 03 | Keep designing from examples |
| To improve | Design documents described classes that did not exist | Earlier versions of these files | Mark each section as implemented or planned |
| To improve | Files were uploaded without a pull request | Commit history, 24 December 2026 | Use a branch and a reviewed PR (Yasmen) |

## 5. Demo outline

1. Run `SmellDemo` to show the old bugs (commands in `docs/CODE-GUIDE.md`).
2. Show `TimePeriod`, the two policies and the coordinator.
3. Run `bash scripts/test.sh`.
4. Explain what is planned: Adapter, Decorator, State and layers.
