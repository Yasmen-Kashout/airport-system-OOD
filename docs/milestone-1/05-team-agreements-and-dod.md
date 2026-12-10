# 05 — Team Agreement, Definition of Done & Repository Workflow

**Team:** Sana Rizgar ([@Sanaa00](https://github.com/Sanaa00)) — Scrum Master / Vision & Contract, Test & Acceptance Lead.
Yasmen Ahmad ([@yasmen-med](https://github.com/yasmen-med)) — OO Model Lead, Product Owner proxy / Repo & CI.
**Repository:** https://github.com/yasmen-med/airport-system-OOD

## 1. Definition of Done (Template C.4)
A backlog item is **Done** only when all of these are true:
- [ ] Behaviour matches the story's Acceptance Examples (Given/When/Then, including **state afterwards**).
- [ ] Boundary cases are covered: empty state, overlap, adjacent `[start,end)`, different resource, invalid period.
- [ ] Domain invariants hold; no internal mutable collection or mutable public field is exposed.
- [ ] Domain code contains no console I/O.
- [ ] Test specifications follow Arrange–Act–Assert, and `bash scripts/check.sh` is green locally and in CI.
- [ ] A pull request was reviewed by the other team member (C.8) and all comments are resolved.
- [ ] Docs are updated where behaviour or assumptions changed (README links, assumptions table, decision notes).
- [ ] The Product Owner proxy (Yasmen) accepts the item against its acceptance examples.
- [ ] No known critical defect is open.

**Definition of Ready (to pull a story into Sprint 1):** clear actor and value, at least 3 acceptance examples, dependencies named, assumptions listed, and an estimate no larger than half the sprint capacity.

## 2. Kanban Workboard & Team Agreement (Template C.7)
**Columns:** `Backlog → Ready → Building → Review → Done`

| Column | Entry rule | WIP limit |
|---|---|---|
| Backlog | Ordered by the Product Owner proxy | none |
| Ready | Meets the Definition of Ready | 3 |
| Building | One of us has pulled it and owns it | **2** (one task per person) |
| Review | Open PR with a description and the linked story | **1** (the other member reviews before starting new work) |
| Done | Meets the Definition of Done | none |

**Team agreements**
- Stop starting, start finishing: if Review is full, review first, then build.
- One pull request covers one deliverable or one task. There are **no direct commits to `main`**.
- A review is answered within 24 hours. Nobody merges their own PR; the author merges only after the other member approves.
- Commit messages follow `type(scope): summary`, e.g. `docs(model): add TimePeriod invariants`.
- We check in briefly at least three times a week (chat or in person). Blockers go to the Scrum Master (Sana).
- Disagreements are settled by the acceptance examples first, then by the Product Owner proxy (Yasmen).

**Role split (each member holds two roles)**
| Member | Roles | Owns |
|---|---|---|
| Sana Rizgar | Scrum Master / Vision & Contract; Test & Acceptance Lead | Docs 01, 03, and the test specifications |
| Yasmen Ahmad | OO Model Lead; Product Owner proxy / Repo & CI | Docs 02, 04, 05, README, `check.sh` and CI |

## 3. Pull Request Review Evidence (Template C.8)
Changes to the deliverables go through a pull request in https://github.com/yasmen-med/airport-system-OOD and are reviewed by the other member. The review conversation (comments, replies and approval) is recorded in the PR on GitHub. From Sprint 1 onward, every change follows the same rule.

| PR | Branch | Deliverable inspected | Author | Reviewer | PR link |
|---|---|---|---|---|---|
| PR #1 | `docs/domain-model` | `docs/milestone-1/02-initial-domain-model.md` | Yasmen Ahmad | Sana Rizgar | https://github.com/yasmen-med/airport-system-OOD/pull/1 |

**Review checklist applied by the reviewer in the PR**
- [ ] Scope matches the story (no deferred features slipped in).
- [ ] UML visibility modifiers and relationships are accurate.
- [ ] Every invariant has exactly one responsible class.
- [ ] Acceptance examples are consistent with the UML and the story card.
- [ ] Every acceptance example states the **state afterwards**.
- [ ] `bash scripts/check.sh` passes on a fresh checkout (green check in the Actions tab).

**Review rule:** a PR is merged only after the reviewer approves and every comment has either been fixed (with the fixing commit mentioned in the reply) or explicitly answered.
