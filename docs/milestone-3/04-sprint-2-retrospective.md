# 04 — Sprint 2 Review, PR Review Records & Retrospective

**Milestone 3 · Deliverable 3.4 (Templates C.8 and C.12)** · Team: Sana Rizgar, Yasmen Ahmad

**Important:** this file contains placeholders in square brackets. Every PR link, review comment, hour count, date and retrospective observation must come from your real repository and sprint record. Do not submit this file with the placeholders still in place, and do not record a review that did not happen. The review conversations are recorded on GitHub, and the marker will check them.

## 1. Milestone 3 deliverable status

| Deliverable | File | Status |
|---|---|---|
| 3.1 Adapter and creational patterns | `docs/milestone-3/01-adapter-and-creational-patterns.md` | [Drafted / Reviewed / Merged] |
| 3.2 Strategy and State | `docs/milestone-3/02-strategy-and-state-models.md` | [status] |
| 3.3 Layered architecture | `docs/milestone-3/03-layered-package-architecture.md` and `scripts/check-layers.sh` | [status]. Confirm the script runs green in CI. |
| 3.4 ADR-001 and this file | `docs/ADR-001-layered-architecture.md`, `docs/milestone-3/04-sprint-2-retrospective.md` | [status] |

## 2. Sprint 2 goal and scope

**Goal:** *Staff can release a gate assignment, and gate agents can see the flights assigned to their gate.*

| Item | Points | Notes |
|---|---|---|
| US-03 Release an assignment | 3 | Implemented as the `cancel` transition from Confirmed (02, section 4). Needs the stored assignments from Sprint 1. |
| US-04 Gate agent view | 3 | Read-only. Lists assignments on a gate whose state blocks the gate (`blocksGate()`). |
| DN-02 concurrency decision | Decision | The revisit trigger fired when US-01 reached a sprint. The decision is still open (section 5). |
| A-3 turnaround buffer | Confirmation | Still to be confirmed with the Product Owner. |
| A-8 tier per airline or per flight | Confirmation | New in this milestone. Must be resolved before the Sprint 2 review (01, section 1.2). |

## 3. Capacity: forecast and actual

The forecast comes from the Sprint 2 plan in Milestone 2, section 3: 22 hours available, 4 hours reserve, 18 hours net, about 15 hours allocated and 3 hours buffer.

| Member | Forecast task hours | Actual hours | Notes |
|---|---|---|---|
| Sana Rizgar | [forecast] | [actual] | [what took longer or shorter, and why] |
| Yasmen Ahmad | [forecast] | [actual] | [same] |
| **Total** | [forecast] | [actual] | [did the buffer get used?] |

## 4. Pull Request review records (Template C.8)

| PR | Branch | Deliverable inspected | Author | Reviewer | Link | Merged on |
|---|---|---|---|---|---|---|
| #[n] | `docs/milestone-3-adapter` | `01-adapter-and-creational-patterns.md` | [author] | [reviewer] | [link] | [date] |
| #[n] | `docs/milestone-3-state` | `02-strategy-and-state-models.md` | [author] | [reviewer] | [link] | [date] |
| #[n] | `feat/layer-check` | `scripts/check-layers.sh` and `03-layered-package-architecture.md` | [author] | [reviewer] | [link] | [date] |
| #[n] | `docs/adr-001` | `ADR-001-layered-architecture.md` | [author] | [reviewer] | [link] | [date] |

**Reviewer focus for each PR**

Dependency direction. For every import added in the PR, check it against the matrix in `03`, section 3, and run `bash scripts/check-layers.sh` on the branch. Look for fully qualified names used without an import, which the script cannot see (LC-03).

State transition completeness. The table in `02`, section 4, has 20 cells. Confirm that every cell has exactly one outcome, and that every rejected operation in the test specifications asserts that the state is unchanged (`assertSame`).

Adapter failure coverage. Each row of the translation table in `01`, section 1.5, must have at least one test ID. Confirm that rows 3 and 4 fail closed.

Evidence rule: each PR must contain at least one specific comment that refers to an item on this checklist, and the author must reply to it before merging. Record the commit that fixed each comment.

**Review comments to record**

| PR | Reviewer comment (quote it) | Author response | Commit that fixed it |
|---|---|---|---|
| #[n] | [specific comment] | [response] | [sha] |
| #[n] | [specific comment] | [response] | [sha] |

## 5. Feedback from Milestone 2

| Feedback item (from the marked Milestone 2) | Change made in Milestone 3 | Where |
|---|---|---|
| [paste each lecturer comment from Milestone 2] | [what changed] | [file and section] |
| Milestone 2 retrospective: review comments were too general | Each PR now has a checklist, and every comment must cite one of its items | Section 4 |
| Milestone 2 retrospective: write the failing row before the rule | Every State rule in `02` has a permitted or illegal test row. Confirm that these rows were written first in the history. | `02`, section 6 |
| DN-02: concurrency not yet decided | **Not resolved.** The revisit trigger has fired. Decide before a second user accesses the system. | Section 6 |

## 6. Open risks and decisions

| Risk or decision | Status | Owner | Next step |
|---|---|---|---|
| Tier per airline or per flight (A-8) | Open. Conflicts with A-1. | Yasmen (Product Owner proxy) | Ask the Product Owner. Update `01` and ADR-001 if the answer changes the design. |
| Concurrency (DN-02): two users confirming the same gate at once | Open. The confirm-time check is safe only in one process. | Sana | Choose a strategy before any multi-user use: a lock around confirm, or a single writer. |
| Registry timeout and behaviour during outage (A-6) | Assumed. Not yet confirmed. | Sana | Confirm the 2-second timeout and fail-closed behaviour with airport IT. |
| Turnaround buffer (A-3) | Open | Yasmen | Confirm with the lecturer before the conflict rule is extended. |
| Partial audit (notices only) | Accepted for now | Yasmen | Add an assignment audit decorator if FR-11 must be fully met. |

## 7. Sprint 2 retrospective (Template C.12)

Each entry must link to evidence: a commit, a PR, a CI run or a test result. Do not write an entry that has no evidence.

| Category | Observation | Evidence | Action for Sprint 3 | Owner |
|---|---|---|---|---|
| Went well | [observation] | [link] | [action] | [name] |
| Went well | [observation] | [link] | [action] | [name] |
| To improve | [observation] | [link] | [action] | [name] |
| To improve | [observation] | [link] | [action] | [name] |
| Keep doing | [observation] | [link] | [action] | [name] |

Questions to answer in the team's own words:

Did `check-layers.sh` catch a real violation during the sprint? If it did, link the failing CI run. If it did not, say whether a review caught one that the script missed.

Which State transition was hardest to specify, and did writing the illegal-jump test first change the design?

How many review comments led to a change in a document or in the test specifications? Count them from the PR history.

Did the fail-closed decision change how the demo was planned?

## 8. Demo walkthrough outline (rubric criterion 5)

The walkthrough should take about seven minutes and follow this order.

| Time | Segment | What to show |
|---|---|---|
| 1 min | Vision and scope | Restate the Milestone 1 vision and the Sprint 2 goal. |
| 1.5 min | Adapter and failure contract | Show the table in `01`, section 1.5. Run AD-04 (corrupted record) and AD-09 (timeout), and show that the store is unchanged. |
| 1.5 min | State | Run SI-05, where a cancel on an Active assignment is rejected. Show the same instance is returned, and that the gate is still blocked. |
| 1 min | Layers | Run `bash scripts/check-layers.sh` on the clean tree (exit 0). Add `PlantedViolation.java` and run it again (exit 1). Delete the file. |
| 1 min | ADR-001 | Name two trade-offs: fail-closed availability and the stable, concrete domain. |
| 1 min | Retrospective | State one action for Sprint 3, with its owner. |

Practise the demo from a fresh clone so that every command in it works on a clean checkout.
