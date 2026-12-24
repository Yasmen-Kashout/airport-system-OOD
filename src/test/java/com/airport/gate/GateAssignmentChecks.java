package com.airport.gate;

import com.airport.gate.AssignmentConfirmation.Outcome;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tests T-01 to T-12 from docs/milestone-2/03, plus the policy contract check. */
public final class GateAssignmentChecks {
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static int failures = 0;

    /** Arrange: fixed clock, in-memory store, recording sender, FL-101 on G-A1 10:00-11:00. */
    private static final class Fixture {
        final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
        final List<GateNotice> sent = new ArrayList<>();
        boolean senderFails = false;
        int sendCalls = 0;
        final GateAssignmentCoordinator coordinator = new GateAssignmentCoordinator(
                store, () -> EIGHT,
                notice -> {
                    sendCalls++;
                    if (senderFails) throw new NotificationException("board is down");
                    sent.add(notice);
                },
                Map.of(AirlineTier.STANDARD, new StandardPolicy(),
                       AirlineTier.PRIORITY, new PriorityPolicy()));

        Fixture() {
            store.save(assignment("FL-101", "AL1", "G-A1", at(10, 0), at(11, 0)));
        }

        int stored() {
            return store.findByGate("G-A1").size() + store.findByGate("G-A2").size()
                    + store.findByGate("G-B2").size();
        }

        AssignmentConfirmation request(String airline, String gate, LocalDateTime s, LocalDateTime e) {
            return coordinator.requestAssignment(
                    new AssignmentRequest("FL-202", airline, gate, s, e, AirlineTier.STANDARD));
        }

        AvailabilityResult ask(String gate, LocalDateTime s, LocalDateTime e) {
            return coordinator.checkAvailability(gate, s, e);
        }
    }

    private static LocalDateTime at(int hour, int minute) {
        return EIGHT.withHour(hour).withMinute(minute);
    }

    private static GateAssignment assignment(String flight, String airline, String gate,
                                             LocalDateTime s, LocalDateTime e) {
        return new GateAssignment(flight, airline, gate, new TimePeriod(s, e), AirlineTier.STANDARD);
    }

    private static void check(String id, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + id);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        Fixture f = new Fixture();
        check("T-01 empty schedule",
                f.ask("G-B2", at(9, 0), at(10, 0)) == AvailabilityResult.AVAILABLE && f.stored() == 1);
        check("T-02 overlap",
                f.ask("G-A1", at(10, 30), at(11, 30)) == AvailabilityResult.UNAVAILABLE && f.stored() == 1);
        check("T-03 adjacent after",
                f.ask("G-A1", at(11, 0), at(12, 0)) == AvailabilityResult.AVAILABLE && f.stored() == 1);
        check("T-04 adjacent before",
                f.ask("G-A1", at(9, 0), at(10, 0)) == AvailabilityResult.AVAILABLE && f.stored() == 1);
        check("T-05 different gate",
                f.ask("G-A2", at(10, 0), at(11, 0)) == AvailabilityResult.AVAILABLE && f.stored() == 1);
        check("T-06 equal and reversed period",
                f.ask("G-A1", at(10, 0), at(10, 0)) == AvailabilityResult.INVALID_PERIOD
                && f.ask("G-A1", at(11, 0), at(10, 0)) == AvailabilityResult.INVALID_PERIOD
                && f.stored() == 1);

        f = new Fixture();
        AssignmentConfirmation r = f.request("AL2", "G-A1", at(11, 0), at(12, 0));
        check("T-07 confirmed assignment", r.isConfirmed() && f.stored() == 2 && f.sent.size() == 1
                && f.sent.get(0).equals(new GateNotice("FL-202", "G-A1", new TimePeriod(at(11, 0), at(12, 0)))));

        f = new Fixture();
        r = f.request("AL2", "G-A1", at(10, 30), at(11, 30));
        check("T-08 conflict rejected",
                r.outcome() == Outcome.GATE_CONFLICT && f.stored() == 1 && f.sendCalls == 0);

        f = new Fixture();
        r = f.request("AL2", "G-A2", at(7, 59), at(9, 0));
        boolean pastRejected = r.outcome() == Outcome.PERIOD_IN_PAST && f.stored() == 1 && f.sendCalls == 0;
        check("T-09 past start",
                pastRejected && f.request("AL2", "G-A2", at(8, 0), at(9, 0)).isConfirmed());

        f = new Fixture();
        boolean exact = f.request("AL2", "G-A2", at(12, 0), at(15, 0)).isConfirmed();
        r = f.request("AL2", "G-B2", at(12, 0), at(15, 1));
        check("T-10 duration cap",
                exact && r.outcome() == Outcome.DURATION_EXCEEDED && f.stored() == 2);

        f = new Fixture();
        for (int i = 0; i < 3; i++) {
            f.store.save(assignment("FL-30" + i, "AL3", "G-A2", at(12 + i, 0), at(13 + i, 0)));
        }
        r = f.request("AL3", "G-B2", at(12, 0), at(13, 0));
        check("T-11 quota",
                r.outcome() == Outcome.QUOTA_EXCEEDED && f.stored() == 4 && f.sendCalls == 0);

        f = new Fixture();
        f.senderFails = true;
        r = f.request("AL2", "G-A1", at(11, 0), at(12, 0));
        check("T-12 notification failure",
                r.isConfirmed() && !r.notificationSent() && f.stored() == 2 && f.sendCalls == 1);

        TimePeriod hour = new TimePeriod(at(9, 0), at(10, 0));
        for (GatePolicy policy : List.of(new StandardPolicy(), new PriorityPolicy())) {
            PolicyDecision first = policy.evaluate(hour, 0);
            check("Contract " + policy.getClass().getSimpleName(),
                    first != null && first == policy.evaluate(hour, 0)
                    && policy.evaluate(hour, 100) == PolicyDecision.QUOTA_EXCEEDED);
        }

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
