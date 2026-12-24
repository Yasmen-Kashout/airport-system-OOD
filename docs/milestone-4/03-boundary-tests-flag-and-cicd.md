# 03 — Boundary Contract Tests, Feature Flag Rollout & Five-Stage CI/CD

**Milestone 4 · Deliverable 4.3** · Team: Sana Rizgar, Yasmen Ahmad

Status: specification for peer review. The CR-01 classes are specified here, and the implementation is the team's Sprint 3 work. The characterisation suite from 01 runs now. The pipeline file `.github/workflows/ci.yml` is written, and stages 3 and 4 need the scripts named in section 6.

## 1. Boundary contract tests (Chapter 13.1 to 13.2)

Two boundary adapters are tested with **real** collaborators, not mocks: the **File Approval Register Adapter** (`FilePermitRegister`, reading a TSV file in a temporary folder) and the **External Directory Client** (`HttpLegacyRegistryClient`, calling a real HTTP server that the JDK starts on localhost).

| ID | Adapter | Fault injected | Real setup | Expected at the adapter | Expected at the decision |
|---|---|---|---|---|---|
| BC-01 | File register | Valid active permit covering airline, gate and date | One row in a temporary TSV | One `PermitRecord` with the dates exactly as written | `ALLOWED` |
| BC-02 | File register | Expired approval (`valid_to` before the request date) | Row with `valid_to` yesterday | Record returned with its dates | `NO_VALID_PERMIT` |
| BC-03 | File register | Revoked approval (`status` is `REVOKED`) | Row with status `REVOKED` | Record returned with status `REVOKED` | `NO_VALID_PERMIT` |
| BC-04 | File register | Missing file | Path does not exist | `PermitRegisterUnavailableException` | `PERMIT_REGISTER_UNAVAILABLE` |
| BC-05 | File register | One malformed line (five fields, not six) among valid lines | Three-line file, middle line bad | `PermitRegisterCorruptException`. No partial list is returned. | `PERMIT_REGISTER_CORRUPT`; store unchanged |
| BC-06 | File register | Impossible date (`2026-02-30`) | Row with that date | Corrupt | `PERMIT_REGISTER_CORRUPT` |
| BC-07 | File register | Unknown status (`active` in lower case, or `PENDING`) | Row with that status | Corrupt | `PERMIT_REGISTER_CORRUPT` |
| BC-08 | File register | UTF-8 byte-order mark before the header, as Excel writes it | File begins with the BOM bytes | Corrupt (header does not match) | `PERMIT_REGISTER_CORRUPT` |
| BC-09 | File register | Windows line endings (CRLF) | Valid rows with `\r\n` | Accepted. Same records as BC-01. | `ALLOWED` |
| BC-10 | File register | Header only, no rows | Header line only | Empty list | `NO_VALID_PERMIT` |
| BC-11 | File register | Half-written file: the last row is cut off mid-field | Truncated last row | Corrupt | `PERMIT_REGISTER_CORRUPT` |
| BC-12 | Directory client | HTTP 200 with body `AL1;C` and a trailing newline | Local JDK HTTP server | Client removes one trailing newline. Adapter returns `CHARTER`. | Continues to the admission gate |
| BC-13 | Directory client | HTTP 404 | Server answers 404 | Empty string, mapped to `Optional.empty()` | `UNKNOWN_AIRLINE` |
| BC-14 | Directory client | HTTP 503 | Server answers 503 | `RegistryTimeoutException`, then `DirectoryUnavailableException` | `DIRECTORY_UNAVAILABLE`; store unchanged |
| BC-15 | Directory client | Slow answer: 3 s delay against a 2 s client timeout | Server sleeps 3 s | Exception after about 2 s. The test asserts elapsed time under 2.5 s. | `DIRECTORY_UNAVAILABLE`; store unchanged |
| BC-16 | Directory client | Server not running (connection refused) | Port with no listener | `RegistryTimeoutException` | `DIRECTORY_UNAVAILABLE` |
| BC-17 | Directory client | HTTP 200 with body `AL1;Z` | Server returns the bad category | Adapter: corrupt | `UNRECOGNISED_RECORD` |

BC-01 to BC-11 test the file register. BC-12 to BC-17 test the directory client. The suite has 17 cases, against the minimum of 8.

**Why mocking the parser or the HTTP client defeats a boundary test (Chapter 13.9).** A boundary test exists to check that the adapter and the real external format agree. A mock of the parser returns what the test author believes the parser returns. So the mock cannot find a byte-order mark, a CRLF line ending, a truncated write, an HTTP status that the client maps wrongly, or a timeout that never fires. Those faults live in exactly the code the mock replaces. A mocked HTTP client also hides the 503-to-outage mapping, which is the behaviour the requirement depends on. The rule for this project is that boundary tests use the real file format and a real HTTP server, and mocks are reserved for things outside the boundary, such as the clock and the notification channel, and only in unit tests.

## 2. Feature flag design

| Element | Decision | Reason |
|---|---|---|
| Name | `charter.booking.enabled` | Named after the rule it controls, as the specification requires |
| Default | OFF | The specification requires it. A missing file also means OFF. |
| Storage | `config/flags.properties` | Changeable by the operations team without a code change |
| Reading | On every charter request | A change takes effect on the next request. No restart, no redeploy. |
| Strictness | Only the exact value `true` enables it | `TRUE`, `yes` and `1` all mean OFF, so a typo cannot switch the feature on |
| Failure | Unreadable file means OFF | The flag fails closed, like the rest of the design |
| Position | Checked after the tier is known and before the permit file is read | A refused charter request never touches the permit register |

## 3. End-to-end journeys (Chapter 13.3)

Each journey runs through the same wiring as `AirportApp`, with a fixed clock, a temporary permit file, a temporary flags file, a local directory server, an in-memory store and a recording notification sender. The date is 2026-12-15, and the charter airline is `AL2`, which the directory returns as `C`.

| ID | Flag | Given | When | Then (outcome) | State afterwards | Also checked |
|---|---|---|---|---|---|---|
| **J-1** | OFF | Charter airline with a valid permit. Standard airline `AL1` and Priority airline `AL9` also present. | Charter request on `G-C1` for 30 minutes. Then a Standard and a Priority request in the same run. | Charter: `CHARTER_DISABLED`. Standard and Priority: `CONFIRMED`. | Only the Standard and Priority assignments are stored | Permit file read count is 0 for the charter request. Sender called once per confirmed request. |
| **J-2** | ON | Valid ACTIVE permit for `AL2`, `G-C1`, 2026-12-15 | Charter request on `G-C1` for 30 minutes | `CONFIRMED` | One Confirmed assignment, which blocks the gate | One notice sent |
| **J-3a** | ON | No permit for `AL2` | Charter request | `NO_VALID_PERMIT` | Unchanged | No notice |
| **J-3b** | ON | Permit with `valid_to` 2026-12-14 (expired) | Charter request on 2026-12-15 | `NO_VALID_PERMIT` | Unchanged | No notice |
| **J-3c** | ON | Permit with status `REVOKED` | Charter request | `NO_VALID_PERMIT` | Unchanged | No notice |
| **J-3d** | ON | Valid permit and one charter assignment already active | Second charter request | `QUOTA_EXCEEDED` | Unchanged (one active assignment) | No notice |
| **J-3e** | ON | Valid permit | Charter request for 61 minutes | `DURATION_EXCEEDED` | Unchanged | No notice |
| **J-4a** | ON | Permit file has a malformed line. A Standard booking already exists for `AL1`. | Charter request. Then a new Standard request. | Charter: `PERMIT_REGISTER_CORRUPT`. Standard: `CONFIRMED`. | The existing Standard booking is still Confirmed and unchanged. The new Standard booking is stored. | No exception escapes the coordinator |
| **J-4b** | ON | Permit file missing | Charter request | `PERMIT_REGISTER_UNAVAILABLE` | Unchanged | No exception escapes the coordinator |

J-4 is the fail-closed journey. The failure is confined to the charter tier: a corrupted register refuses charter requests and leaves every other tier working.

## 4. Rollback and flag retirement

**Rollback without redeploying.** To turn the feature off, set `charter.booking.enabled=false` in `config/flags.properties`. The change takes effect on the next charter request. Existing charter bookings are not cancelled. Cancelling them is a business decision for the charter office, and the rollback does not make it silently. To turn the feature back on, set the value to `true`.

| Test | Scenario | Expected |
|---|---|---|
| RB-01 | Flag ON, one charter request confirmed. Flag set OFF. A second charter request. | Second request `CHARTER_DISABLED`. The first booking is still Confirmed. |
| RB-02 | Flag file deleted between two requests | Second request `CHARTER_DISABLED` |
| RB-03 | Flag value written as `TRUE` (capitals) | `CHARTER_DISABLED`. Only the exact value `true` enables the feature. |

**Flag retirement.** When the charter tier is accepted as permanent, the flag is retired in this order. Remove the flag check from `CharterApprovalGate`. Remove the `charter.booking.enabled` entry from `config/flags.properties`. Remove journey J-1's flag-OFF path, and RB-01 to RB-03. Keep the permit checks, the file adapter, the directory client and all boundary tests, because they are still needed. Update ADR-002 to record that the flag is retired. The retirement is proposed when the feature has run for two sprints with no rollback and the owner signs it off.

## 5. Why this ordering matters

The flag is checked before the register is read, so a disabled feature touches no permit data. The directory lookup runs before the flag, because the tier is not known until the directory answers. Those two facts follow from the coordinator order in 02, section 7.

## 6. Five-stage CI/CD pipeline (Chapter 13.4 and 13.8)

```mermaid
flowchart LR
    S1["Stage 1<br/>Compile and architecture check<br/>javac release 17, check-layers.sh"] --> S2
    S2["Stage 2<br/>Fast unit and characterisation<br/>run-legacy-characterisation.sh"] --> S3
    S3["Stage 3<br/>Boundary and contract integration<br/>real files, real local HTTP server"] --> S4
    S4["Stage 4<br/>End-to-end journeys<br/>flag OFF and flag ON (matrix)"] --> S5
    S5["Stage 5 (main only)<br/>Release jar and evidence<br/>layer check, flow metrics, ADR"]
```

| Stage | Runs | Fails the build when | Produces |
|---|---|---|---|
| 1 Compile and architecture | `javac --release 17` over `src/main`; `scripts/check-layers.sh` | Compilation fails, or any forbidden import, including imports of the legacy package | Compiled classes |
| 2 Fast unit and characterisation | `scripts/run-legacy-characterisation.sh`. Unit suite added as the domain grows. | Any characterisation case changes | Harness log |
| 3 Boundary and contract | `scripts/run-boundary-tests.sh` (to be written): BC-01 to BC-17 | Any boundary case fails, or a test times out | Test log |
| 4 End-to-end | `scripts/run-e2e.sh --flag off` and `--flag on` (to be written): J-1 to J-4b and RB-01 to RB-03 | Any journey fails in either flag state | Journey log for each flag state |
| 5 Release and evidence | Builds `airport-gate-<sha>.jar`, collects the layer check, flow metrics and ADR-002 | Any earlier stage failed (the job depends on them) | Jar and evidence folder, uploaded as one artifact |

Stage 5 runs only for pushes to `main`. Stages 3 and 4 call scripts that the team writes in Sprint 3. Until those scripts exist, the pipeline is red at those stages, and that is the honest state of the repository.

**CI, Continuous Delivery and Continuous Deployment.** These are three different claims. Continuous Integration means every change is merged to the main branch often and every change is built and tested automatically. Our stages 1 to 4 do that. Continuous Delivery means that every change on main is releasable and that a person decides when to deploy. Stage 5 makes the release artefact and its evidence, so main is always releasable. Continuous Deployment means every green change goes to production automatically. We do not do that. The airport's change board approves deployments. The feature flag is what allows CR-01 to be merged while it is still OFF, which separates deployment from release.

## 7. Pipeline file

The pipeline is `.github/workflows/ci.yml`. It replaces any existing workflow in the team repository, so merge its stages with the team's current file rather than overwriting it.
