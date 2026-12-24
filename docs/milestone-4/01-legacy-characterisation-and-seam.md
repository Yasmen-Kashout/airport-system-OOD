# 01 — Legacy Characterisation, Seam & Safe Refactoring

**Milestone 4 · Deliverable 4.1** · Team: Sana Rizgar, Yasmen Ahmad

Status: draft for peer review. Results marked **verified** were produced by compiling and running the code in `src/`, not written by hand. Each expected fine was also checked by hand (section 4).

## 0. Which legacy code this covers

The starter legacy report for this milestone is a gate-overstay fine report for the airport domain: it charges airlines for aircraft that stay at a gate after their scheduled end. The class in `src/main/java/airport/gate/legacy/` is a reference version written to the smell list in the Milestone 4 specification. The starter code in the team repository may differ. If it does, replace it, then re-record the gold master (section 2) and regenerate the table (section 4). The method stays the same.

## 1. Smell and hidden-dependency diagnosis

| ID | Where in the baseline | Smell | Why it matters |
|---|---|---|---|
| S-1 | First two lines of `generateReport()` | Hidden dependencies: `LocalDateTime.now()` and `OverstayDao.loadAll()` | The output changes every minute and depends on a database. A test cannot fix the clock or choose the data. |
| S-2 | `overstay - 10` and `(chargeable + 14) / 15` | Policy numbers hardcoded: a 10-minute grace period and 15-minute blocks | A policy change means editing a formula buried in the report. |
| S-3 | `if (r.tier().equals("PRIORITY"))` with an `else` branch | Two hardcoded rates. Every other tier falls into the `else` branch. | This is the basis of suspected defect SD-01 (section 5). |
| S-4 | The whole method | Calculation, formatting and output in one 40-line method | The fee cannot be tested without building the table text, and the table cannot change without touching the fees. |
| H-1 | Every `String.format` call | Depends on the default locale for the decimal separator. Not triggered in the sandbox. | On a machine whose locale uses a comma decimal separator, a fine prints as `25,00` and the suite fails. Not fixed yet (section 7). |
| H-2 | Repository | No tests | Nothing pins current behaviour, so every edit is a guess. |

## 2. Gold master (step 0, before any edit)

The public method reads the system clock, so its header line changes on every run. The gold master therefore compares the whole report with the header line masked as `Generated: <masked>`. The masked output of the database sample, recorded on the baseline code, is:

```
GATE OVERSTAY REPORT
Generated: <masked>
Flight    Airline  Gate   Tier      Overstay       Fine
--------  -------  -----  --------  --------  ---------
FL-101    AL1      G-A1   STANDARD        12      25.00
FL-202    AL9      G-A2   PRIORITY        40     120.00
FL-303    AL3      G-B2   STANDARD         0       0.00
-------------------------------------------------------
Total fines: 145.00
```

**Verified:** the seam version (step 1) produces identical masked output. The diff is empty.

## 3. The seam

A seam is a place where behaviour can be changed without editing the code at that place. Here the seam is an overloaded, package-private method that takes the clock and the records as arguments. The public signature does not change, so existing callers are unaffected.

```java
// Step 1: the public method delegates. The hidden dependencies are isolated on one line.
public String generateReport() {
    return generateReport(LocalDateTime.now(), OverstayDao.loadAll());   // S-1 now isolated here
}

/** Seam: the clock and the data are arguments, so tests can fix both. */
String generateReport(LocalDateTime now, List<OverstayRecord> records) {
    // ...the same body as before...
}
```

The seam is package-private because only tests in the same package need it. Production code keeps using the public method.

## 4. Characterisation table

The table was recorded through the seam, so each case fixes the clock at 2026-12-15 09:00 and supplies its own records. Each case pins what the report prints today, including the exact formatting and the boundaries of the grace period and the blocks. The expected texts are in `CharacterisationHarness.java`.

| ID | Input | Chargeable minutes | Blocks | Pinned fine | What it pins |
|---|---|---|---|---|---|
| C-01 | STANDARD, 0 min over | 0 | 0 | 0.00 | On time costs nothing |
| C-02 | STANDARD, 10 min over | 0 | 0 | 0.00 | The grace period covers exactly 10 minutes |
| C-03 | STANDARD, 11 min over | 1 | 1 | 25.00 | The first chargeable minute starts a block |
| C-04 | STANDARD, 25 min over | 15 | 1 | 25.00 | Fifteen chargeable minutes is still one block |
| C-05 | STANDARD, 26 min over | 16 | 2 | 50.00 | The sixteenth chargeable minute starts a second block |
| C-06 | PRIORITY, 40 min over | 30 | 2 | 120.00 | The Priority rate is 60.00 per block |
| C-07 | STANDARD, 5 min early | 0 | 0 | 0.00 | An early vacate is clamped to zero minutes |
| C-08 | CHARTER, 40 min over | 30 | 2 | 50.00 | An unknown tier is charged the STANDARD rate (SD-01, pinned, not fixed) |
| C-09 | No records | n/a | n/a | 0.00 | An empty day still prints the header, separators and total |
| C-10 | Three rows (the database sample) | n/a | n/a | 145.00 | The full report text; this is the gold master |

Each chargeable minute count is the overstay minus the 10-minute grace period, floored at zero. Blocks are the chargeable minutes divided by 15, rounded up. The fines follow from the rates (25.00 STANDARD, 60.00 PRIORITY).

The full printed text for C-08, which is the case that matters for CR-01, is:

```
GATE OVERSTAY REPORT
Generated: 2026-12-15 09:00
Flight    Airline  Gate   Tier      Overstay       Fine
--------  -------  -----  --------  --------  ---------
FL-404    AL2      G-C1   CHARTER         40      50.00
-------------------------------------------------------
Total fines: 50.00
```

## 5. Suspected defect log

| Field | SD-01 |
|---|---|
| Where | The `else` branch of the fee rule (baseline) and `fineFor` (after step 2) |
| Observed | Any tier other than `PRIORITY` is charged the STANDARD rate. This includes unknown codes and misspellings. Case C-08 pins it: a CHARTER overstay of 40 minutes prints 50.00. |
| Suspected defect | The report falls back silently to a default rate that no one has approved for unknown tiers. Whether an unknown tier should be refused, flagged, or charged at STANDARD is a policy question for the requirement owner. |
| Why it is not fixed here | Structural refactoring must not change behaviour. A fix changes printed totals, so it is a separate, reviewed change that also updates C-08. |
| Impact on CR-01 | CHARTER is a new tier. If this report runs over charter overstays before SD-01 is decided, charter overstays will be charged the STANDARD rate. See risk R-1 in 02. |
| Owner and next step | The requirement owner (Product Owner proxy). The decision is needed before CR-01 goes live. |

## 6. Refactoring sequence (behaviour-preserving)

Each step was compiled and run against the characterisation harness before the next step began.

| Step | Refactoring | Change | Harness result (verified) |
|---|---|---|---|
| s0 | Gold master recorded | None | Baseline output recorded |
| s1 | Introduce the seam (Extract Method plus overload) | Public method delegates to `generateReport(now, records)` | 11 passed, 0 failed (gold master identical) |
| s2 | Extract Method: fee calculation | `fineFor(tier, blocks)`; the SD-01 fallback is moved intact | 11 passed, 0 failed |
| s3 | Extract Method: table formatting | `formatHeader()` and `formatRow(...)` | 11 passed, 0 failed |
| s4 | Extract Class (Move Method): fee schedule | `OverstayFeeSchedule` holds the grace period, block length, rates, `blocksFor` and `fineFor` | 11 passed, 0 failed |

The harness has 11 checks: the 10 cases in section 4, plus G-01, which checks the public method against the gold master with the header masked.

**Proof that the guard bites.** A harness that always passes protects nothing, so each step was tested against three deliberate changes, each applied to a copy of the final code:

| Injected change | Result (verified) |
|---|---|
| Grace period changed from 10 to 11 minutes | FAIL C-03 and C-05 |
| Priority rate changed from 60.00 to 61.00 | FAIL C-06, C-10 and G-01 |
| "Fixing" SD-01 so unknown tiers pay nothing | FAIL C-08 |

So the suite detects each kind of behaviour change, and it protects SD-01 from being fixed by accident.

**Rule for the team.** If a case fails during a refactoring, the refactoring is wrong. Do not edit the expected text. Only the requirement owner can approve a changed expected value, and that approval is recorded in the pull request.

## 7. What was deliberately not changed

SD-01 is not fixed. Fixing it changes behaviour and needs a decision (section 5).

H-1 (locale) is not fixed. The fix is to format with `Locale.ROOT`. That changes output on machines with a non-English locale, so it also needs approval.

The database access (`OverstayDao`) is still a stub. A real database would need its own adapter and seam. That is a later step, and it follows the same method.

## 8. Legacy quarantine

The legacy package is outside the four layers from Milestone 3. `scripts/check-layers.sh` now forbids every layer from importing it, so legacy behaviour cannot leak into new code. The legacy report is retired once the new fee logic produces the same fines on the gold master data, and the team has agreed that the two match.

## 9. How to run

```
bash scripts/run-legacy-characterisation.sh
```

The script needs Java 17. The expected result is `11 passed, 0 failed`. The baseline writes `\n` explicitly instead of `%n`, so the same expected text matches on Windows and Linux.
