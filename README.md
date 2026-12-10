# Airport Management System (AMS) — Gate Assignment & Dispatch Core

**Module:** SE506 Object-Oriented Development and Agile Practices — University of Kurdistan Hewlêr
**Milestone:** 1 — Sprint 0 Kickoff
**Selected domain:** Airport Management System, narrowed to the **Gate Assignment & Availability** core (an equivalent of Domain B/C: a resource, booked for non-overlapping `[start, end)` intervals, with tiered quotas).
**Starting point:** The AMS is an existing, working system whose gate-assignment code has seven known smells. See [docs/00-existing-system-and-smells.pdf](docs/00-existing-system-and-smells.pdf).
**Approvals:** The airport domain and a team of two members were approved by the Module Leader, Dr. Polla Abdulhamid Fattah, during class.

## Team
| Member | Role in Sprint 0 | GitHub |
|---|---|---|
| Sana Rizgar | Scrum Master / Vision & Contract | [@Sanaa00](https://github.com/Sanaa00) |
| Yasmen Ahmad | OO Model Lead | [@yasmen-med](https://github.com/yasmen-med) |
| Sana Rizgar | Test & Acceptance Lead | [@Sanaa00](https://github.com/Sanaa00) |
| Yasmen Ahmad | Product Owner proxy / Repo & CI | [@yasmen-med](https://github.com/yasmen-med) |

Each team member holds two roles (a team of two covers four role areas).

## Milestone 1 Documents
| # | Deliverable | File |
|---|---|---|
| 1.1 | Vision, scope & decision notes | [docs/milestone-1/01-vision-and-scope.md](docs/milestone-1/01-vision-and-scope.md) |
| 1.2 | Initial domain model & encapsulation fix | [docs/milestone-1/02-initial-domain-model.md](docs/milestone-1/02-initial-domain-model.md) |
| 1.3 | Backlog, story card & acceptance examples | [docs/milestone-1/03-backlog-and-acceptance.md](docs/milestone-1/03-backlog-and-acceptance.md) |
| 1.4 | Wireframes & capacity-aware plan | [docs/milestone-1/04-wireframes-and-plan.md](docs/milestone-1/04-wireframes-and-plan.md) |
| 1.5 | DoD, team agreement & PR review | [docs/milestone-1/05-team-agreements-and-dod.md](docs/milestone-1/05-team-agreements-and-dod.md) |

Source SRS: *Airport Management System – Agile SRS v1.0* (22 Nov 2026).

## Milestone 2 Documents (Sprint 1)
| # | Deliverable | File |
|---|---|---|
| 2.1 | Smells and SOLID model (SRP, OCP, LSP) | [docs/milestone-2/01-smells-and-solid-model.md](docs/milestone-2/01-smells-and-solid-model.md) |
| 2.2 | Interfaces, DIP and composition root | [docs/milestone-2/02-interfaces-and-dip.md](docs/milestone-2/02-interfaces-and-dip.md) |
| 2.3 | TDD episodes, AAA tests and test doubles | [docs/milestone-2/03-tdd-and-test-doubles.md](docs/milestone-2/03-tdd-and-test-doubles.md) |
| 2.4 | Sprint 1 review, PR records and retrospective | [docs/milestone-2/04-sprint-1-retrospective.md](docs/milestone-2/04-sprint-1-retrospective.md) |

## Verify from a fresh checkout
```bash
bash scripts/check.sh
```
The same check runs in GitHub Actions (`.github/workflows/ci.yml`) on every push and pull request.
