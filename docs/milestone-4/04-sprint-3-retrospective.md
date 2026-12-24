# 04 — Sprint 3 Review, PR Review Records & Retrospective

**Milestone 4 · Deliverable 4.4 (Templates C.8 and C.12)** · Team: Sana Rizgar, Yasmen Ahmad

**Important:** this file contains placeholders in square brackets. Every PR link, review comment, hour count, date and retrospective observation must come from your real repository and sprint record. Do not submit with placeholders still in place, and do not record a review that did not happen. The marker checks the GitHub review threads against this file.

## 1. Milestone 4 deliverable status

| Deliverable | File | Status |
|---|---|---|
| 4.1 Legacy characterisation, seam and refactoring | `docs/milestone-4/01-legacy-characterisation-and-seam.md`, `src/main/java/airport/gate/legacy/`, `src/test/java/airport/gate/legacy/CharacterisationHarness.java` | [Drafted / Reviewed / Merged]. The harness passes 11 of 11 at every refactoring step. |
| 4.2 Flow metrics and change impact | `docs/milestone-4/02-flow-metrics-and-change-impact.md`, `scripts/flow-metrics.py`, `docs/milestone-4/metrics/work-items.csv` | [status]. Results table needs the script output from your board data. |
| 4.3 Boundary tests, flag, journeys, pipeline | `docs/milestone-4/03-boundary-tests-flag-and-cicd.md`, `.github/workflows/ci.yml`, `config/flags.properties` | [status]. Boundary and end-to-end suites are specified; implementation status [status]. |
| 4.4 ADR-002 and this file | `docs/ADR-002-injected-change-and-flag.md`, `docs/milestone-4/04-sprint-3-retrospective.md` | [status] |

**CR-01 implementation status:** [specified / partly implemented / implemented]. Record exactly which of the classes in 02, section 8 exist in `src/main/java` before the demo.

## 2. Sprint 3 goal and scope

**Goal:** *Charter operators can be booked behind a default-OFF feature flag, with approval checked against the permit register, and the legacy report is characterised before anything else changes.*

| Item | Points | Status |
|---|---|---|
| Characterisation suite and seam for the legacy fee report | [points] | Done (11 of 11 at every step) |
| CR-01 domain: `CharterPolicy`, `AdmissionGate`, `CharterApprovalGate`, ports | [points] | [status] |
| CR-01 adapters: `FilePermitRegister`, `PropertiesFeatureFlags`, `HttpLegacyRegistryClient` | [points] | [status] |
| Boundary suite BC-01 to BC-17 | [points] | [status] |
| End-to-end journeys J-1 to J-4b, rollback RB-01 to RB-03 | [points] | [status] |
| Pipeline stages 3 and 4 scripts | [points] | [status] |
| Decision: A-8 (tier per airline or per flight) | Decision | [status] |
| Decision: SD-01 (unknown tiers in the legacy report) | Decision | [status] |

## 3. Capacity: forecast and actual

| Member | Forecast task hours | Actual hours | Notes |
|---|---|---|---|
| Sana Rizgar | [forecast] | [actual] | [what took longer or shorter, and why] |
| Yasmen Ahmad | [forecast] | [actual] | [same] |
| **Total** | [forecast] | [actual] | [was the buffer needed?] |

## 4. Pull request review records (Template C.8)

| PR | Branch | Deliverable inspected | Author | Reviewer | Link | Merged on |
|---|---|---|---|---|---|---|
| #[n] | `docs/milestone-4-legacy` | Characterisation harness, seam, refactoring steps (01) | [author] | [reviewer] | [link] | [date] |
| #[n] | `feat/cr01-domain` | `CharterPolicy`, `AdmissionGate`, `CharterApprovalGate`, ports | [author] | [reviewer] | [link] | [date] |
| #[n] | `feat/cr01-adapters` | File register, flag adapter, HTTP directory client, boundary suite | [author] | [reviewer] | [link] | [date] |
| #[n] | `ci/five-stage-pipeline` | `ci.yml`, stage 3 and 4 scripts | [author] | [reviewer] | [link] | [date] |
| #[n] | `docs/adr-002` | ADR-002 and the footprint | [author] | [reviewer] | [link] | [date] |

**Reviewer focus for each PR**

Characterisation. The reviewer confirms that no expected text in `CharacterisationHarness.java` was changed to make a refactoring pass. Any change to an expected value must be linked to an approval from the requirement owner. The reviewer also confirms that the three injected-change checks in 01, section 6, still fail when run on the branch.

Extension. For CR-01, the reviewer runs `git diff --stat main -- <group 1 paths>` and confirms the output is empty (02, section 8). The reviewer then checks that the total of group 2 is under 25 changed lines. Any change to a group 1 class is a reason to request changes, unless the PR explains it.

Boundary tests. The reviewer checks that no boundary test mocks the file parser or the HTTP client. A mock in a boundary test is a reason to request changes (03, section 1).

Flag and journeys. The reviewer confirms that the flag defaults to OFF, that the flag is read before the permit file on every charter request, and that J-1 proves Standard and Priority requests are unaffected.

Layers. The reviewer runs `bash scripts/check-layers.sh` on the branch. A forbidden import, including an import of the legacy package, fails the review.

Evidence rule. Every PR has at least one specific comment that refers to an item on the relevant checklist, and the author replies to it before merging. The fixing commit is recorded.

**Review comments to record**

| PR | Reviewer comment (quote it) | Author response | Commit that fixed it |
|---|---|---|---|
| #[n] | [specific comment] | [response] | [sha] |
| #[n] | [specific comment] | [response] | [sha] |

## 5. Feedback from Milestone 3

| Feedback item (from the marked Milestone 3) | Change made in Milestone 4 | Where |
|---|---|---|
| [paste each lecturer comment from Milestone 3] | [what changed] | [file and section] |
| Milestone 3 retrospective: reviews were too general | Every PR has a checklist, and every comment must cite it | Section 4 |
| Milestone 3 open decision: A-8, tier per airline or per flight | [decision and date] | `01` section 1.2, `02` section 5 |
| Milestone 3 retrospective: concurrency (DN-02) not decided | [status]. The register is read-only, which reduces the risk, but the write path is still unresolved. | Section 6 |

## 6. Open risks and decisions

| Risk or decision | Status | Owner | Next step |
|---|---|---|---|
| SD-01: legacy report charges unknown tiers at STANDARD (R-1) | Open. Blocks go-live of CR-01. | Yasmen (Product Owner proxy) | Decision from the requirement owner. A fix is a separate reviewed change that updates C-08. |
| A-8: tier per airline or per flight | [status] | Yasmen | Confirm with the Product Owner. Revise ADR-002 if the answer changes the lookup. |
| A-9: registry returns category `C` | [status] | Sana | Confirm with airport IT. Until it does, every charter request is refused (R-3). |
| A-6: registry timeout and fail-closed behaviour | [status] | Sana | Confirm with airport IT. |
| H-1: locale-dependent formatting | Open. Not triggered. | Sana | Decide whether to pin `Locale.ROOT`. It changes output on non-English machines, so it needs approval. |
| Permit register ownership and update process (A-11) | [status] | Yasmen | Agree with the charter office who edits the file, and how a half-written file is prevented (use write-then-rename). |

## 7. Sprint 3 retrospective (Template C.12)

Each entry links to evidence: a commit, a PR, a CI run or a test result. Do not write an entry that has no evidence.

| Category | Observation | Evidence | Action for Milestone 5 or next sprint | Owner |
|---|---|---|---|---|
| Went well | [observation] | [link] | [action] | [name] |
| Went well | [observation] | [link] | [action] | [name] |
| To improve | [observation] | [link] | [action] | [name] |
| To improve | [observation] | [link] | [action] | [name] |
| Keep doing | [observation] | [link] | [action] | [name] |

Questions to answer in the team's own words, with evidence.

Did the characterisation suite catch a change during the refactoring that you would otherwise have missed? If so, link the failing run.

Did the boundary suite find a fault in the adapters that a mock would have hidden? Name the test ID and the fault.

Did any group 1 class change during the CR-01 work? If so, why, and was the change reviewed?

Did the flag or the fail-closed design change how you planned the demo?

How many review comments changed a file? Count them from the PR history.

## 8. Demo walkthrough outline (rubric criterion 5)

The walkthrough takes about seven minutes. Practise it from a fresh clone, so every command works on a clean checkout.

| Time | Segment | What to show |
|---|---|---|
| 1 min | Legacy seam | Show the seam and the gold master. Run `bash scripts/run-legacy-characterisation.sh`: 11 passed. |
| 1 min | Guard proof | Inject the grace-period change (10 to 11). Show FAIL C-03 and C-05. Revert it. |
| 1 min | Footprint | Show `git diff --stat` for the group 1 classes (empty) and the group 2 total. Show the footprint diagram. |
| 1.5 min | Flag and journeys | Run J-1 with the flag OFF: charter refused as `CHARTER_DISABLED`, Standard and Priority confirmed. Flip the flag to `true` in `config/flags.properties` and run J-2 without a restart. |
| 1 min | Fail closed | Run J-4a: a malformed permit line refuses the charter request, and the existing Standard booking is unchanged. |
| 1 min | Pipeline | Show the five stages in the Actions tab, with the stage dependencies. Explain why stage 5 runs only on main. |
| 1 min | Decision and retro | Name one trade-off in ADR-002, then one Sprint 4 action with its owner. |

Explain, in the walkthrough, that the characterisation expected values were recorded from running the code and checked by hand, and say which values were checked by hand.
