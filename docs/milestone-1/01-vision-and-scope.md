# 01 — Vision, Scope Boundaries & Decision Notes

## 1. Vision Statement
For **Flight Operations Staff** at the airport, the Gate Assignment Core will let them check whether a departure gate is free for a requested time window and reserve it for a flight, so that **no two flights are ever assigned to the same gate at overlapping times and every request gets a clear, explainable outcome**. The system is deliberately bounded to **in-memory gate scheduling rules** (tiered quotas, duration caps, non-overlapping `[start, end)` intervals); it does not integrate with airline systems, notifications, authentication, or physical gate hardware.

## 2. Scope Boundary Table
| Category | Capabilities |
|---|---|
| **(1) Baseline Starter Capability** (the AMS already exists and runs; see `docs/00-existing-system-and-smells.pdf`) | Flights, passengers, bookings, check-in, gates and employees already work. Gate assignment lives in one monolithic `GateCoordinator`: it assigns a flight to a gate, applies Standard/Priority limits, and prints the result to the console. It has seven known smells (S-1 to S-7) such as an exposed mutable list, public fields, no interval check and hard-coded rules. |
| **(2) Selected Next Vertical Slice (Sprint 1)** — US-02 first; the Sprint 1 MVP then adds US-01 and US-05 (designed in Milestone 2) | **Inspect gate availability** for a gate and period without creating or modifying any assignment. Returns `AVAILABLE`, `UNAVAILABLE`, or `INVALID_PERIOD`. Includes the `TimePeriod` value object and read-only access to the gate schedule. |
| **(3) Deliberately Deferred** | Creating/confirming assignments (US-01), tier quota & duration enforcement (US-05), releasing assignments (US-03), gate-agent flight view (US-04), authentication/roles (SRS FR-10), persistence/database, notifications of gate changes, turnaround buffer between flights, concurrency control, flight/passenger/booking/check-in/employee modules, UI beyond low-fi wireframes. |

## 3. Assumptions and Constraints
### Fixed constraints (not negotiable this semester)
- C-1: Java 17 (optional implementation), plain Java, no frameworks.
- C-2: Deliverables are Markdown + Mermaid in a Git repository; every change through a pull request with one peer review.
- C-3: Time intervals are half-open `[start, end)`; a period ending when another starts is **not** a conflict.
- C-4: SRS out-of-scope items stay out (air traffic control, baggage, cargo, payment, maintenance, hotel).

### Temporary assumptions (to confirm with the Product Owner / airport representatives)
| ID | Assumption | Confirm by |
|---|---|---|
| A-1 | Two tiers: **Standard** (scheduled flights) and **Priority** (medical, government, diverted flights). | Sprint 1 refinement |
| A-2 | Standard: max **3** active assignments per airline, max **180 min** per assignment. Priority: max **6** active, max **360 min**. (Used from US-05 onward; US-02 ignores quotas.) | Before US-05 is Ready |
| A-3 | Zero turnaround buffer between consecutive flights at a gate (SRS open question: "what buffer is required?"). | Before US-01 is Ready |
| A-4 | All times are local airport time, minute precision, no time zones or daylight-saving handling. | Sprint 2 |
| A-5 | A gate is identified by a non-blank string ID (e.g. `G-A1`). | Sprint 1 |

## 4. Decision Notes
### DN-01 — Use simulated in-memory storage for early sprints
- **Choice:** The gate schedule is held in memory inside the domain model; no database.
- **Rationale:** Lets the team focus on OO invariants and acceptance behaviour; removes setup cost within a short sprint.
- **Current limitation:** Data is lost on restart; cannot be shared between users; no audit history (SRS FR-11).
- **Revisit trigger:** Revisit when the Product Owner needs data to survive a restart for a demo, **or** before any story that requires audit history or multi-user access is pulled into a sprint.

### DN-02 — Defer authentication, roles and concurrency
- **Choice:** Sprint 1–2 assume a single trusted caller (Flight Operations Staff); no login, no role checks, single-threaded access.
- **Rationale:** SRS roles (FR-10) and concurrent-use reliability are real needs but belong to a later security/robustness slice; mixing them in now would make the first slice too large (INVEST: Small).
- **Current limitation:** Anyone with access to the code can call any operation; two simultaneous requests could both see "available".
- **Revisit trigger:** Revisit when the first story that **modifies** assignments reaches Sprint Planning (US-01), at which point we decide on a concurrency strategy, **or** when a real user besides the team uses the system.
