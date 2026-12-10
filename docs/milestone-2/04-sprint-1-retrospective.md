# M2-04 — Sprint 1 Review, Pull Request Evidence and Retrospective

**Team:** Sana Rizgar (Scrum Master / Vision & Contract, Test & Acceptance Lead) and Yasmen Ahmad (OO Model Lead, Product Owner proxy / Repo & CI).

## 1. Workboard Status and Sprint 1 Review
Status against our Definition of Done (`docs/milestone-1/05-team-agreements-and-dod.md`).

| Item | Result | Evidence |
|---|---|---|
| US-02 Inspect availability | **Done** | AQ-01..AQ-05 (M1) and tests T-01..T-06 (M2-03) |
| EN-01 Check gate | **Done** | `scripts/check.sh` and CI workflow run on every PR |
| US-01 Assign flight to gate | **Done (design + tests)** | `AssignmentRequest`, policy model (M2-01), failure policy (M2-02), T-07..T-09, T-12 |
| US-05 Tier quotas and duration caps | **Done (design + tests)** | `GatePolicy` contract (M2-01), T-10, T-11 |
| US-03 Release an assignment | Not started | Moved to Sprint 2 |
| US-04 Gate agent view | Not started | Moved to Sprint 2 |

## 2. Capacity: Forecast vs Actual
Forecast comes from the Milestone 1 plan (net budget 18.0 h, 15.0 h allocated, 3.0 h buffer).

| Member | Forecast task hours | Actual hours (record at sprint end) |
|---|---|---|
| Sana Rizgar | 7.75 | ____ |
| Yasmen Ahmad | 7.25 | ____ |
| **Total** | **15.0** | ____ |

Compare the total with the 18.0 h net budget: if the actual total is above 15.0 h, the difference was taken from the 3.0 h buffer, which is what the buffer is for.

## 3. Sprint 2 Forecast
Goal: *Staff can release a gate assignment and gate agents can see the flights of their gate.*

| Item | Points | Why now |
|---|---|---|
| US-03 Release an assignment | 3 | Needs stored assignments from Sprint 1 |
| US-04 Gate agent view | 3 | Read-only view over `findByGate` |
| Update DN-02 (concurrency) | — | Its revisit trigger fired: a story that modifies assignments (US-01) reached a sprint |
| Rule check with lecturer: turnaround buffer (A-3) | — | Needed before conflict rule is extended |

Planned capacity: 22 h available, 4 h reserve, 18 h net, about 15 h allocated and 3 h buffer.

## 4. Pull Request Review Records
Repository: https://github.com/yasmen-med/airport-system-OOD. Review comments and replies are recorded in each PR on GitHub.

| PR | Deliverable inspected | Author | Reviewer | Link |
|---|---|---|---|---|
| #2 | `docs/milestone-2/01-smells-and-solid-model.md` (SOLID contracts, LSP) | Yasmen Ahmad | Sana Rizgar | https://github.com/yasmen-med/airport-system-OOD/pull/2 |
| #3 | `docs/milestone-2/03-tdd-and-test-doubles.md` (AAA completeness) | Sana Rizgar | Yasmen Ahmad | https://github.com/yasmen-med/airport-system-OOD/pull/3 |
| #1 (Sprint 0) | `docs/milestone-1/02-initial-domain-model.md` | Yasmen Ahmad | Sana Rizgar | https://github.com/yasmen-med/airport-system-OOD/pull/1 |

**Reviewer checklist for these PRs**
- [ ] The policy contract has preconditions, postconditions and invariants, and the LSP example is realistic.
- [ ] Each interface contains only methods the coordinator calls.
- [ ] Every AAA test has Arrange, Act and Assert, and every rejected request checks that state is unchanged.
- [ ] Each test double is used for the right reason (stub, fake, spy/mock, fault, dummy).
- [ ] The reviewer names at least one concrete improvement in the PR conversation.

## 5. Sprint 1 Retrospective (Template C.12)
Evidence used: PR #1 and the Sprint 0 commit history of the repository.

| | Observation | Evidence |
|---|---|---|
| **Went well** | The automated gate works: the check ran on PR #1 and passed before merge. | PR #1, Checks tab |
| **Went well** | Author and reviewer were different people and the review was approved from the reviewer's own account. | PR #1, Conversation tab |
| **Did not go well** | The only review comment on PR #1 was a one-word approval, so it did not show what was checked. | PR #1, Conversation tab |
| **Did not go well** | The first documents were uploaded together in one batch instead of one document per branch. | Commit history |

**Improvement we will apply in Sprint 2 (workflow):** every pull request review must contain at least one specific comment that refers to an item of the reviewer checklist (for example "AQ-03 states the state afterwards, good" or "the failure policy does not say who catches the exception"), and the author must reply to it before merging.

**Second improvement (modelling):** before writing any new rule, write its failing AAA test row first (as in the Red step), so the design is driven by a concrete example.

**Keep doing:** one document per branch, the other member reviews, merge only when the check is green.
