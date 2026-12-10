# 04 — Sprint 1 Review, Capacity, PR Evidence & Retrospective

**Milestone 2 · Sprint 1 · Owner:** Sana Rizgar (Scrum Master)

> **Evidence rule.** Every field marked **[TO FILL]** must be completed from the team's GitHub board, pull request history, and time log before submission. This draft does not invent hours, PR numbers, reviewer comments, or dates. The design content in the other three documents is complete.

## 1. Sprint 1 Goal (Milestone 2 version)

Staff and the system can answer whether a gate is free for a period without changing the schedule, and can book a gate only when the period is valid, in the future, conflict-free, within the tier's limits, and notified once. Every rule has one named owner, one contract, and tests that name the mistakes they would catch.

## 2. Workboard and Definition of Done Status

Columns follow the Milestone 1 agreement: Backlog → Ready → Building → Review → Done.

| Item | Target column | DoD status | Evidence |
|---|---|---|---|
| US-02 model, AQ-01 to AQ-05 tests (docs 01 §4–5, 03 T-01 to T-08) | Review, then Done after merge | Open: peer review pending | [TO FILL: PR link] |
| US-01 model, contracts, and tests (docs 01 and 02, 03 T-09 to T-21) | Review | Open: peer review pending | [TO FILL: PR link] |
| Notification port and failure policy (doc 02 §5) | Review | Open: Product Owner acceptance pending | [TO FILL: PR link] |
| Scope change DN-03 and assumptions A-6 to A-8 | Review | Open: Product Owner acceptance pending (DoD item 8) | [TO FILL: date accepted] |
| Gap resolutions G-1 to G-4 | Review | Open: reviewed in the same PR as doc 01 | [TO FILL: PR link] |
| EN-01 check gate extended to Milestone 2 headings | Backlog (Sprint 2) | Not started | Moved to Sprint 2 (EN-02) |

**DoD items to confirm before Done:** the Product Owner proxy accepts each item against its acceptance examples; the README links are current (done in this milestone); no critical defect is open.

## 3. Capacity: Forecast and Actuals

**Forecast baseline (Milestone 1, document 04 §2.1):** 11.0 available hours each, 2.0 hours reserve each, 9.0 net planning hours each, 18.0 in total. The forecast below reuses those net hours. The team confirms that before the actuals are compared.

**Planned Sprint 1 tasks (Milestone 2):**

| ID | Task | Owner | Planned h | Actual h |
|---|---|---|---|---|
| R1 | Scope decision DN-03 and gap analysis G-1 to G-4 | Yasmen | 1.0 | [TO FILL] |
| R2 | Doc 01: smells, change pressures, after model, responsibility table, OCP | Yasmen | 2.0 | [TO FILL] |
| R3 | Doc 01: BookingPolicy contract, LSP example, stopping points | Yasmen | 1.5 | [TO FILL] |
| R4 | Doc 02: interfaces, ISP and DIP, failure policy, Composition Root wiring | Yasmen | 2.0 | [TO FILL] |
| R5 | Doc 03: 21-row AAA table and policy contract cases | Sana | 2.5 | [TO FILL] |
| R6 | Doc 03: test doubles table and rule coverage map | Sana | 1.0 | [TO FILL] |
| R7 | Doc 03: two Red–Green–Refactor episodes | Sana | 1.0 | [TO FILL] |
| R8 | Doc 04: board status, capacity, PR records, retrospective | Sana | 1.0 | [TO FILL] |
| R9 | Peer PR reviews (Yasmen reviews Sana's PR; Sana reviews Yasmen's PR) | Yasmen 0.75 / Sana 0.75 | 1.5 | [TO FILL] |
| R10 | Walkthrough rehearsal (both members) | Yasmen 0.5 / Sana 0.5 | 1.0 | [TO FILL] |

**Balance check (planned):**

| Member | Planned task hours | Net budget | Unallocated buffer | Actual hours | Variance (actual − planned) |
|---|---|---|---|---|---|
| Yasmen Ahmad (R1–R4, R9, R10) | 1.0 + 2.0 + 1.5 + 2.0 + 0.75 + 0.5 = 7.75 | 9.0 | 1.25 | [TO FILL] | [TO FILL] |
| Sana Rizgar (R5–R8, R9, R10) | 2.5 + 1.0 + 1.0 + 1.0 + 0.75 + 0.5 = 6.75 | 9.0 | 2.25 | [TO FILL] | [TO FILL] |
| **Total** | **14.5** | **18.0** | **3.5** | [TO FILL] | [TO FILL] |

The 3.5 hours of unallocated buffer absorb PR rework and any clarification of assumptions A-2 and A-3.

## 4. Pull Request Review Records (Template C.8)

The review conversation and approval are recorded on GitHub. The table below lists the three pull requests planned for Milestone 2. GitHub assigns the numbers when they are opened, so the numbers are placeholders.

| PR | Branch (planned) | Deliverable | Author | Reviewer | PR link | Improvement found in review (SOLID or AAA) | Resolved? |
|---|---|---|---|---|---|---|---|
| PR #[TO FILL] | `docs/milestone-2-model` | 01 | Yasmen Ahmad | Sana Rizgar | [TO FILL] | [TO FILL: quote the reviewer's comment and say what changed] | [TO FILL: fixing commit] |
| PR #[TO FILL] | `docs/milestone-2-tests` | 03 | Sana Rizgar | Yasmen Ahmad | [TO FILL] | [TO FILL: quote the reviewer's comment and say what changed] | [TO FILL: fixing commit] |
| PR #[TO FILL] | `docs/milestone-2-interfaces` | 02 | Yasmen Ahmad | Sana Rizgar | [TO FILL] | [TO FILL: quote the reviewer's comment and say what changed] | [TO FILL: fixing commit] |

**Review focus for each pull request (set before review starts):**
- **Model (01):** Every class in the after diagram appears in the responsibility table. Every rule has exactly one owner (INV table). Every policy override keeps the base preconditions and does not throw on valid input (LSP contract). The scope change DN-03 is listed.
- **Tests (03):** Every row has an Arrange, an Act, and an Assert that states the state afterwards. Every row names the mutant it catches. Every acceptance example from Milestone 1 (AQ-01 to AQ-05) is covered.
- **Interfaces (02):** The availability checker's dependencies are one reader. No adapter name appears in a domain class. The failure policy names the outcome the caller receives.

**Rule for these records:** at least two of the three reviews must show a concrete improvement that changed the document. A comment like "LGTM" does not count. The quotes and links are pasted from GitHub; the summary above is not a substitute for them.

## 5. Sprint 1 Retrospective (Template C.12)

### 5.1 What went well

- **Checking the Milestone 1 examples against the new rules found four design gaps before any implementation.** G-1 to G-4 are recorded with their resolutions in doc 01, section 0.1. This is direct evidence for the Sprint 1 goal.
- **The clock requirement exposed a hidden dependency.** The first attempt read the machine clock, and the test would have passed or failed depending on the date it ran. The episode is recorded in doc 03, section 2 (Episode 2).
- **The contradiction between the `TimePeriod` invariant and the `INVALID_PERIOD` result was resolved without weakening either.** Invalid input is reported as a result, and an invalid period object still cannot exist (G-1).

### 5.2 What did not go well

- **Scope drift in Milestone 1.** The Milestone 1 scope excluded booking and notifications. Milestone 2 requires both. The change was found while designing, not at Sprint Planning, and is recorded as DN-03.
- **Milestone 1 documents contradicted each other.** INV-1 and AQ-05 disagreed about what an invalid period produces (G-1). The Milestone 1 pull request checklist did not catch it, because the checklist checks each document on its own, not the documents against each other.
- **No automated check for Milestone 2 yet.** `scripts/check.sh` verifies only the Milestone 1 headings. The Definition of Done asks for a green check, so the Milestone 2 documents currently have no automated gate.
- [TO FILL: anything from the team's own experience this sprint: time overruns, review rework, communication problems, and so on. Only write what actually happened.]

### 5.3 The one improvement for Sprint 2

**Every row in the AAA table must name the mutant it is designed to catch.** The last column of doc 03, section 3, is where this goes. A pull request that adds or edits a test row without a named mutant is returned by the reviewer. This turns "the test checks something" into "the test would fail if this specific mistake were made".

- **Owner:** Sana Rizgar (Test & Acceptance Lead).
- **Check:** Yasmen Ahmad applies the rule in the review of the next test pull request. The review comment is recorded in the PR.

## 6. Actions

| Action | Owner | Due | How it is checked |
|---|---|---|---|
| Apply the named-mutant rule to every test row (section 5.3) | Sana | Sprint 2 planning | Next test pull request review |
| Extend the check script and workflow to Milestone 2 headings (EN-02) | Yasmen | Sprint 2, first week | Green check on the Actions tab |
| Get Product Owner acceptance of DN-03 and A-6 to A-8 | Yasmen | Sprint 1 review | Recorded with a date in doc 01 |
| Confirm the A-2 quota and duration values with the airport representative | Sana | Before US-05 is Ready | Assumptions table updated |
| Complete every [TO FILL] in this document from GitHub and the time log | Sana | Before submission | Search the file for "TO FILL": no results |

## 7. Milestone 1 Feedback

| Feedback item | Source | How it is handled in Milestone 2 |
|---|---|---|
| [TO FILL: paste the instructor's Milestone 1 feedback here] | Module Leader | [TO FILL] |
| Encapsulation leak S-1 (internal list exposed) | Milestone 1, doc 02 | Resolved in the design: readers return unmodifiable copies; test T-20 checks it. |
| Hard-coded tier limits S-5 | Milestone 1, doc 02 | Resolved: limits live in the policy classes; tests T-13, T-14, T-15, T-16, T-17, T-18, T-21 check them. |
| Off-by-one overlap S-4 | Milestone 1, doc 02 | Resolved: `TimePeriod.overlaps`; tests T-03 and T-04 check both sides of the boundary. |

## 8. Sprint 2 Forecast

| ID | Item | Estimate (points) | Notes |
|---|---|---|---|
| US-03 | Release an assignment | 3 | Uses `ScheduleWriter`. Needs A-7 confirmed. Needs three acceptance examples to meet the Definition of Ready. |
| US-04 | Gate-agent view of flights on a gate | 3 | Read-only. Uses `GateScheduleReader` only, so the checker's design can be reused. |
| EN-02 | Extend the check script and workflow to Milestone 2 | 2 | Closes the green-gate gap in section 5.2. |
| EN-03 | Run contract cases C-1 to C-3 against every `BookingPolicy` | 2 | Gives evidence for the LSP contract. |
| Decision | Confirm the A-2 limits and decide on the turnaround buffer (A-3) | 1 | Unblocks the remaining part of US-05. |

**Capacity assumption:** 9.0 net hours each, as in Sprint 1, until Sprint 2 planning re-forecasts it using the actuals in section 3.

**Sprint 2 scope note:** Story points are estimates made in Sprint 2 planning. They are not commitments until the Definition of Ready is met for each story.
