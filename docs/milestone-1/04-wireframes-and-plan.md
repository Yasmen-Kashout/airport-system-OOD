# 04 — Wireframes & Capacity-Aware Sprint 1 Plan

## 1. Wireframes (low-fidelity)

### View A — Submit a Gate Assignment Request *(for US-01, deferred; shown to fix the vocabulary)*
```
+------------------------------------------------------+
| GATE ASSIGNMENT REQUEST                              |
+------------------------------------------------------+
| Flight reference : [ FL-202            ]             |
| Gate             : [ G-A1          v ]               |
| Date             : [ 2026-12-14        ]             |
| Start time       : [ 11:00 ]   End time : [ 12:00 ]  |
| Airline tier     : (o) Standard   ( ) Priority       |
|                                                      |
|   [ Check availability ]      [ Submit request ]     |
+------------------------------------------------------+
```

### View B — Request Outcome (Confirmation / Rejection) *(US-01, deferred)*
```
+------------------------------------------------------+
| REQUEST OUTCOME                                      |
+------------------------------------------------------+
| Status  : CONFIRMED  |  GATE_CONFLICT | INVALID_PERIOD|
| Message : "FL-202 assigned to G-A1, 11:00-12:00."    |
|           or "G-A1 is taken by FL-101 10:00-11:00."  |
+----------+---------+-------------+-------------------+
| Flight   | Gate    | Start       | End               |
+----------+---------+-------------+-------------------+
| FL-202   | G-A1    | 11:00       | 12:00             |
+----------+---------+-------------+-------------------+
|                          [ Back to request ]         |
+------------------------------------------------------+
```

### View C — Read-Only Availability Enquiry *(Sprint 1, US-02)*
```
+------------------------------------------------------+
| GATE AVAILABILITY ENQUIRY            (read-only)     |
+------------------------------------------------------+
| Gate  : [ G-A1 v ]  Date : [ 2026-12-14 ]            |
| From  : [ 10:30 ]   To   : [ 11:30 ]                 |
|                         [ Check availability ]       |
+------------------------------------------------------+
| RESULT : UNAVAILABLE                                 |
| Reason : overlaps FL-101 (10:00-11:00)               |
+----------+----------+----------+---------------------+
| Flight   | Gate     | Start    | End                 |
+----------+----------+----------+---------------------+
| FL-101   | G-A1     | 10:00    | 11:00               |
+----------+----------+----------+---------------------+
| (No assignment is created or changed by this screen) |
+------------------------------------------------------+
```

## 2. Capacity-Aware Sprint 1 Plan (Template C.6)
**Sprint 1 goal:** *Staff can ask whether a gate is free for a period and get a correct, explainable answer without any change to the schedule* (US-02).

> Replace member names and hours with your team's real availability before submission. Figures below are an example that adds up.

### 2.1 Capacity
| Member | Available hours | Coordination & admin reserve | **Net planning hours** |
|---|---|---|---|
| Member A | 12.0 | 2.0 | 10.0 |
| Member B | 10.0 | 2.0 | 8.0 |
| Member C | 12.0 | 2.0 | 10.0 |
| Member D | 8.0 | 1.5 | 6.5 |
| **Total** | **42.0** | **7.5 (≈18%)** | **34.5** |

Reserve covers stand-ups, Moodle/Git admin, meetings and context switching (target 15–20%).

### 2.2 Task breakdown
| ID | Task | Category | Owner | Hours |
|---|---|---|---|---|
| T1 | Refine availability contract (method signature, result types) | Contract/Examples refinement | A | 3.0 |
| T2 | Refine AQ-01..AQ-05 with concrete data and unchanged-state checks | Contract/Examples refinement | D | 2.0 |
| T3 | Model `TimePeriod` with INV-1 and `[start,end)` overlap | OO modelling / optional implementation | A | 3.0 |
| T4 | Model immutable `GateAssignment`; private schedule with unmodifiable copy | OO modelling / optional implementation | B | 3.5 |
| T5 | Model `checkAvailability` + `AvailabilityResult` in the coordinator | OO modelling / optional implementation | C | 3.5 |
| T6 | Separate console adapter from domain (optional Java wiring) | OO modelling / optional implementation | B | 2.0 |
| T7 | AAA test specification for AQ-01..AQ-05 | AAA test specification | C | 4.0 |
| T8 | Boundary + state-unchanged test specification (adjacent, reversed, equal) | AAA test specification | D | 3.0 |
| T9 | Peer PR review of every deliverable (C.8) | Peer review | A 1.0, B 1.0, C 0.5, D 0.5 | 3.0 |
| T10 | Walkthrough rehearsal (vision, slice, UML, capacity plan) | Walkthrough | A 0.5, B 0.5, C 1.0, D 0.5 | 2.5 |
| | **Allocated total** | | | **29.5** |

### 2.3 Balance check
| Member | Task hours | Net budget | Unallocated buffer |
|---|---|---|---|
| Member A | 7.5 | 10.0 | 2.5 |
| Member B | 7.0 | 8.0 | 1.0 |
| Member C | 9.0 | 10.0 | 1.0 |
| Member D | 6.0 | 6.5 | 0.5 |
| **Total** | **29.5** | **34.5** | **5.0** |

**Result:** 34.5 net − 29.5 allocated = **5.0 h unallocated uncertainty buffer (≈14.5% of net)**. Buffer is not pre-assigned; it absorbs rework from PR feedback and clarified rules (A-3, A-4).
