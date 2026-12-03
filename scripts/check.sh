#!/usr/bin/env bash
# Verifies that all Milestone 1 deliverables exist and contain their required headings.
set -u
fail=0
D="docs/milestone-1"

need_file() { [ -f "$1" ] && echo "OK   file    $1" || { echo "FAIL file    $1 (missing)"; fail=1; }; }
need_head() { # file, heading
  if [ -f "$1" ] && grep -qF -- "$2" "$1"; then echo "OK   heading $1 :: $2"
  else echo "FAIL heading $1 :: $2"; fail=1; fi
}

need_file README.md
need_file scripts/check.sh
need_file .github/workflows/ci.yml

f="$D/01-vision-and-scope.md"; need_file "$f"
for h in "## 1. Vision Statement" "## 2. Scope Boundary Table" "## 3. Assumptions and Constraints" "## 4. Decision Notes" "DN-01" "DN-02" "Revisit trigger"; do need_head "$f" "$h"; done

f="$D/02-initial-domain-model.md"; need_file "$f"
for h in "## 1. Starter Smell Diagnosis" "## 2. Domain Invariants" "## 3. UML Class Diagram" "classDiagram" "## 4. Scenario Responsibility Walkthrough"; do need_head "$f" "$h"; done

f="$D/03-backlog-and-acceptance.md"; need_file "$f"
for h in "## 1. Epics and Ordered Backlog" "## 2. INVEST Check" "## 3. Story Card" "## 4. Acceptance Examples" "AQ-01" "AQ-02" "AQ-03" "AQ-04" "AQ-05" "EN-01" "US-05"; do need_head "$f" "$h"; done

f="$D/04-wireframes-and-plan.md"; need_file "$f"
for h in "## 1. Wireframes" "View A" "View B" "View C" "## 2. Capacity-Aware Sprint 1 Plan" "unallocated uncertainty buffer"; do need_head "$f" "$h"; done

f="$D/05-team-agreements-and-dod.md"; need_file "$f"
for h in "## 1. Definition of Done" "## 2. Kanban Workboard" "WIP limit" "## 3. Pull Request Review Evidence"; do need_head "$f" "$h"; done

for l in 01-vision-and-scope 02-initial-domain-model 03-backlog-and-acceptance 04-wireframes-and-plan 05-team-agreements-and-dod; do
  need_head README.md "docs/milestone-1/$l.md"
done

if [ "$fail" -eq 0 ]; then echo "ALL CHECKS PASSED"; else echo "CHECKS FAILED"; fi
exit "$fail"
