# M2-03 — Simulated TDD, AAA Test Suite and Test Doubles

Fixture used in the tests unless stated otherwise: fixed clock **2026-12-14 08:00**. Gate `G-A1` holds `FL-101` (airline `AL1`, Standard) for `[10:00, 11:00)` on that date. Gates `G-A2` and `G-B2` are empty.

## 1. Red-Green-Refactor Episodes
### Episode 1 — Read-only availability with adjacent periods (US-02)
| Step | What happens |
|---|---|
| **Red** | Write T-03 first: `G-A1` holds `[10:00, 11:00)`; ask `[11:00, 12:00)`; expect `AVAILABLE`. The first naive version uses `<=` in the overlap check, so it returns `UNAVAILABLE`. The test fails: *expected AVAILABLE, got UNAVAILABLE*. |
| **Green** | Smallest change: a period overlaps only if `a.start < b.end && b.start < a.end`. T-03 passes; T-01 and T-02 still pass. |
| **Refactor** | Move the comparison out of the coordinator into `TimePeriod.overlaps`, delete the inline duplicate, rerun T-01 to T-06. Behaviour is unchanged. |

### Episode 2 — Time-sensitive rule using the injected Clock (US-01)
| Step | What happens |
|---|---|
| **Red** | Write T-09 first: clock fixed at 08:00; request `[07:59, 09:00)`; expect `PERIOD_IN_PAST`, nothing stored, sender called 0 times. It fails because there is no past check (the request returns `CONFIRMED`). A test using the real system time could not be repeatable, which is why the `Clock` interface exists. |
| **Green** | Smallest change: if `period.start` is before `clock.now()`, return `PERIOD_IN_PAST`. The boundary `start == 08:00` is accepted. |
| **Refactor** | Extract a private `isInPast(period)`, remove any direct system-time call from the coordinator, rerun the whole suite. |

## 2. AAA Test Suite (12 Tests)
| ID | Test | Arrange | Act | Assert |
|---|---|---|---|---|
| T-01 | Empty schedule | Empty store | Check `G-B2` `[09:00, 10:00)` | `AVAILABLE`; store still empty |
| T-02 | Overlap | Fixture | Check `G-A1` `[10:30, 11:30)` | `UNAVAILABLE`; store still has 1 assignment |
| T-03 | Adjacent after (end = start) | Fixture | Check `G-A1` `[11:00, 12:00)` | `AVAILABLE`; store unchanged |
| T-04 | Adjacent before (off-by-one) | Fixture | Check `G-A1` `[09:00, 10:00)` | `AVAILABLE`; store unchanged |
| T-05 | Different gate, same time | Fixture | Check `G-A2` `[10:00, 11:00)` | `AVAILABLE`; store unchanged |
| T-06 | Equal and reversed period | Fixture | Check `G-A1` `[10:00, 10:00)` and `[11:00, 10:00)` | Both `INVALID_PERIOD`; store unchanged |
| T-07 | Confirmed assignment | Fixture, recording sender | Request `FL-202`, `AL2`, `G-A1`, `[11:00, 12:00)`, Standard | `CONFIRMED`; store has 2; sender got exactly 1 notice with `FL-202`, `G-A1`, `11:00-12:00` |
| T-08 | Conflict rejected | Fixture, recording sender | Request `FL-303`, `G-A1`, `[10:30, 11:30)` | `GATE_CONFLICT`; store still 1; sender called 0 times |
| T-09 | Past start (clock boundary) | Fixture, clock 08:00 | Request `[07:59, 09:00)` on `G-A2`; then `[08:00, 09:00)` on `G-A2` | First: `PERIOD_IN_PAST`, nothing stored, sender 0 calls. Second: `CONFIRMED` (start = now is allowed) |
| T-10 | Standard duration cap | Fixture | Request on `G-A2` for exactly 180 min; then 181 min | 180: `CONFIRMED`. 181: `DURATION_EXCEEDED`, state unchanged |
| T-11 | Standard quota | Airline `AL3` already has 3 active assignments on other gates | 4th request from `AL3` | `QUOTA_EXCEEDED`; store unchanged; sender 0 calls |
| T-12 | Notification failure | Fixture, failing sender | Valid request `FL-202` on `G-A1` `[11:00, 12:00)` | `CONFIRMED` with `notificationSent = false`; assignment stored; sender called exactly once |

Coverage: happy paths (T-07), exact boundaries (T-03, T-04, T-09, T-10), off-by-one (T-04), past-date rejection with a fixed clock (T-09), and state invariance on every rejected request (T-02, T-06, T-08 to T-11).

## 3. Test Doubles
| Double | Type | Used in | Purpose |
|---|---|---|---|
| `FixedClock(2026-12-14 08:00)` | **Stub** | T-07 to T-12 | Returns a known time so past-date rules are repeatable |
| `StubPolicy` (always returns a chosen `PolicyDecision`) | **Stub** | Coordinator-only tests | Check that the coordinator maps each decision to the right outcome without real tier rules |
| `InMemoryAssignmentStore` | **Fake** | All tests | A real but tiny working store; tests can inspect its contents to prove state is unchanged |
| `RecordingNotificationSender` | **Spy / Mock** | T-07, T-08, T-11 | Records every notice. As a **spy** the test inspects the recorded list afterwards; as a **mock** the test pre-declares "expect exactly 1 call with this payload" (T-07) or "expect 0 calls" (T-08, T-11) |
| `FailingNotificationSender` | **Fault double** | T-12 | Throws `NotificationException` to prove the partial-failure policy |
| `NullNotificationSender` | **Dummy** | T-01 to T-06 | Passed only because the constructor needs one; availability checks never call it |

Stub = supplies fixed answers. Spy/Mock = checks what was called. Fake = simple working replacement. Fault double = deliberately fails. Dummy = filler that is never used.
