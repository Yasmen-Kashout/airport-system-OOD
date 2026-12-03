# 05 — Team Agreement, Definition of Done & Repository Workflow

## 1. Definition of Done (Template C.4)
A backlog item is **Done** only when all of these are true:
- [ ] Behaviour matches the story's Acceptance Examples (Given/When/Then, including **state afterwards**).
- [ ] Boundary cases are covered: empty state, overlap, adjacent `[start,end)`, different resource, invalid period.
- [ ] Domain invariants hold; no internal mutable collection or mutable public field is exposed.
- [ ] Domain code contains no console I/O.
- [ ] Tests follow Arrange–Act–Assert and pass locally and in CI (`bash scripts/check.sh` is green).
- [ ] A pull request was reviewed by a teammate other than the author (C.8) and all comments resolved.
- [ ] Docs updated where behaviour or assumptions changed (README links, assumptions table, decision notes).
- [ ] The Product Owner proxy accepts the item against its acceptance examples.
- [ ] No known critical defect open.

**Definition of Ready (for pulling a story into Sprint 1):** clear actor/value, ≥3 acceptance examples, dependencies named, assumptions listed, estimate ≤ half the sprint capacity.

## 2. Kanban Workboard & Team Agreement (Template C.7)
**Columns:** `Backlog → Ready → Building → Review → Done`

| Column | Entry rule | WIP limit |
|---|---|---|
| Backlog | Ordered by the Product Owner proxy | none |
| Ready | Meets Definition of Ready | 4 |
| Building | Someone has pulled it and owns it | **3** (max 1 per person; team of 4 ⇒ 3 keeps one person free to review) |
| Review | Open PR with description and linked story | **2** |
| Done | Meets Definition of Done | none |

**Team agreements**
- Stop starting, start finishing: if Review is at its limit, review before building.
- Pull requests ≤ one deliverable or task; **no direct commits to `main`**.
- Reviews are answered within 24 h; the author does not merge their own PR.
- Commit messages: `type(scope): summary` (e.g. `docs(model): add TimePeriod invariants`).
- Daily 10-minute check-in (chat or in person); blockers go to the Scrum Master.
- Disagreements are settled by acceptance examples first, then by the Product Owner proxy.

## 3. Pull Request Review Evidence (Template C.8)
> ⚠️ **Fill this in with your real PR.** Do not submit this section with placeholders: the rubric requires meaningful, genuine review evidence.

| Field | Entry |
|---|---|
| PR link / number | _TODO: https://github.com/<org>/<repo>/pull/1_ |
| Author | _TODO_ |
| Reviewer (not the author) | _TODO_ |
| Deliverable inspected | _e.g. docs/milestone-1/02-initial-domain-model.md_ |
| Review date | _TODO_ |

**Review checklist (reviewer ticks):**
- [ ] Scope matches the story (no deferred features slipped in).
- [ ] UML visibility modifiers and relationships are accurate.
- [ ] Every invariant has exactly one responsible class.
- [ ] Acceptance examples are consistent with the UML and the story card.
- [ ] Every AQ states the **state afterwards**.
- [ ] `bash scripts/check.sh` passes on a fresh checkout.

**Reviewer comments → author response → resolution:**
| # | Comment | Response | Resolved by commit |
|---|---|---|---|
| 1 | _TODO_ | _TODO_ | _TODO_ |

**Outcome:** _Approved / Changes requested → approved_
