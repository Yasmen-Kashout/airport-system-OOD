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

**Team:** Sana Rizgar (Scrum Master / Vision & Contract, Test & Acceptance Lead) and Yasmen Ahmad (OO Model Lead, Product Owner proxy / Repo & CI).

### 2.1 Capacity
| Member | Available hours | Coordination & admin reserve | **Net planning hours** |
|---|---|---|---|
| Sana Rizgar | 11.0 | 2.0 | 9.0 |
| Yasmen Ahmad | 11.0 | 2.0 | 9.0 |
| **Total** | **22.0** | **4.0 (≈18%)** | **18.0** |

The reserve covers check-ins, Moodle/Git administration, meetings and context switching (target 15–20%). It is deducted before any task is planned.

### 2.2 Task breakdown
| ID | Task | Category | Owner | Hours |
|---|---|---|---|---|
| T1 | Refine availability contract (method signature, result types) | Contract/Examples refinement | Sana | 1.5 |
| T2 | Refine AQ-01..AQ-05 with concrete data and unchanged-state checks | Contract/Examples refinement | Sana | 2.0 |
| T3 | Model `TimePeriod` with INV-1 and the `[start, end)` overlap rule | OO modelling / optional implementation | Yasmen | 2.0 |
| T4 | Model immutable `GateAssignment` and a private schedule exposed only as an unmodifiable copy | OO modelling / optional implementation | Yasmen | 2.0 |
| T5 | Model `checkAvailability` and `AvailabilityResult` in the coordinator | OO modelling / optional implementation | Yasmen | 2.0 |
| T6 | AAA test specification for AQ-01..AQ-05 | AAA test specification | Sana | 2.0 |
| T7 | Boundary and state-unchanged test specification (adjacent, equal, reversed) | AAA test specification | Sana | 1.0 |
| T8 | Peer PR review: Sana reviews Yasmen's PR (0.75 h), Yasmen reviews Sana's PR (0.75 h) | Peer PR review | Sana 0.75 / Yasmen 0.75 | 1.5 |
| T9 | Walkthrough rehearsal (vision, slice, UML, capacity plan), both together | Walkthrough rehearsal | Sana 0.5 / Yasmen 0.5 | 1.0 |
| | **Allocated total** | | | **15.0** |

### 2.3 Balance check
| Member | Task hours | Net budget | Unallocated buffer |
|---|---|---|---|
| Sana Rizgar (T1, T2, T6, T7, T8, T9) | 1.5 + 2.0 + 2.0 + 1.0 + 0.75 + 0.5 = 7.75 | 9.0 | 1.25 |
| Yasmen Ahmad (T3, T4, T5, T8, T9) | 2.0 + 2.0 + 2.0 + 0.75 + 0.5 = 7.25 | 9.0 | 1.75 |
| **Total** | **15.0** | **18.0** | **3.0** |

**Result:** 18.0 net − 15.0 allocated = **3.0 h unallocated uncertainty buffer (≈17% of net)**. The buffer is not pre-assigned. It absorbs rework from PR feedback and rules that get clarified later (assumptions A-3 and A-4).
