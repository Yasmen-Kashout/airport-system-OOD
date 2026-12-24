# 03 — Boundary Contract Tests, Feature Flag Rollout & CI/CD

**Milestone 4 · Deliverable 4.3** · Team: Sana Rizgar, Yasmen Ahmad

**Status:** the pipeline in section 5 is **implemented**. CR-01, its tests and the flag are **design only**.

## 1. Boundary tests (planned)

These use a real temporary file, not a mock, so that real format faults are found.

| ID | Permit file | Expected |
|---|---|---|
| BC-01 | Valid active permit | Allowed |
| BC-02 | Expired permit | `NO_VALID_PERMIT` |
| BC-03 | Revoked permit | `NO_VALID_PERMIT` |
| BC-04 | Missing file | `PERMIT_REGISTER_UNAVAILABLE` |
| BC-05 | Malformed line | `PERMIT_REGISTER_CORRUPT` |
| BC-06 | Impossible date | `PERMIT_REGISTER_CORRUPT` |
| BC-07 | Header only | `NO_VALID_PERMIT` |
| BC-08 | Windows line endings | Accepted |

## 2. Feature flag

`charter.booking.enabled` is OFF by default. Only the exact value `true` turns it on. It is read on each charter request, before the permit file.

## 3. Journeys (planned)

| ID | Flag | Request | Expected |
|---|---|---|---|
| J-1 | OFF | Charter, Standard and Priority | Charter refused; the others confirmed |
| J-2 | ON | Charter with a valid permit | Confirmed |
| J-3 | ON | Charter without a valid permit | `NO_VALID_PERMIT`, nothing stored |
| J-4 | ON | Charter with a damaged permit file | Charter refused; Standard still works |

## 4. Rollback and retirement

To roll back, set the flag to `false`; existing bookings stay. When the feature is permanent, remove the flag check and its tests, and keep the permit tests.

## 5. Pipeline today

`.github/workflows/ci.yml` runs on pushes to `main` and on pull requests.

```mermaid
flowchart LR
    A[Checkout] --> B[check.sh: documents] --> C[Java 17] --> D[test.sh: compile and tests]
```

## 6. Planned five stages

| Stage | Content |
|---|---|
| 1 | Compile and layer check |
| 2 | Unit tests |
| 3 | Boundary tests |
| 4 | Journeys with the flag OFF and ON |
| 5 | Build the release jar (main only) |

The current pipeline gives Continuous Integration. It does not build a release or deploy.
