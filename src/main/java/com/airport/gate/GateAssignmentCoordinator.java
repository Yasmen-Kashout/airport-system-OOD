package com.airport.gate;

import com.airport.gate.AssignmentConfirmation.Outcome;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Runs one request from start to end. It never prints (fixes S-6). */
public final class GateAssignmentCoordinator {
    private final AssignmentStore store;
    private final Clock clock;
    private final NotificationSender sender;
    private final Map<AirlineTier, GatePolicy> policies;

    public GateAssignmentCoordinator(AssignmentStore store, Clock clock, NotificationSender sender,
                                     Map<AirlineTier, GatePolicy> policies) {
        this.store = store;
        this.clock = clock;
        this.sender = sender;
        this.policies = Map.copyOf(policies);
    }

    /** Read only: never changes anything. */
    public AvailabilityResult checkAvailability(String gateId, LocalDateTime start, LocalDateTime end) {
        TimePeriod period;
        try {
            period = new TimePeriod(start, end);
        } catch (IllegalArgumentException e) {
            return AvailabilityResult.INVALID_PERIOD;
        }
        return hasConflict(gateId, period) ? AvailabilityResult.UNAVAILABLE : AvailabilityResult.AVAILABLE;
    }

    public AssignmentConfirmation requestAssignment(AssignmentRequest request) {
        TimePeriod period;
        try {
            period = new TimePeriod(request.start(), request.end());
        } catch (IllegalArgumentException e) {
            return AssignmentConfirmation.rejected(Outcome.INVALID_PERIOD, e.getMessage());
        }
        LocalDateTime now = clock.now();
        if (period.start().isBefore(now)) {
            return AssignmentConfirmation.rejected(Outcome.PERIOD_IN_PAST, "The start time is in the past.");
        }
        PolicyDecision decision = policies.get(request.tier())
                .evaluate(period, activeCount(request.airlineCode(), now));
        if (decision == PolicyDecision.DURATION_EXCEEDED) {
            return AssignmentConfirmation.rejected(Outcome.DURATION_EXCEEDED, "Too long for this tier.");
        }
        if (decision == PolicyDecision.QUOTA_EXCEEDED) {
            return AssignmentConfirmation.rejected(Outcome.QUOTA_EXCEEDED, "Airline quota reached.");
        }
        if (hasConflict(request.gateId(), period)) {
            return AssignmentConfirmation.rejected(Outcome.GATE_CONFLICT,
                    "Gate " + request.gateId() + " is already taken in this period.");
        }
        GateAssignment assignment = new GateAssignment(request.flightRef(), request.airlineCode(),
                request.gateId(), period, request.tier());
        store.save(assignment);
        return confirm(assignment);
    }

    public List<GateAssignment> assignmentsForGate(String gateId) {
        return List.copyOf(store.findByGate(gateId));
    }

    private AssignmentConfirmation confirm(GateAssignment a) {
        String message = "Gate " + a.gateId() + " assigned to " + a.flightRef() + ".";
        try {
            sender.send(new GateNotice(a.flightRef(), a.gateId(), a.period()));
            return new AssignmentConfirmation(Outcome.CONFIRMED, message, a, true);
        } catch (NotificationException e) {
            return new AssignmentConfirmation(Outcome.CONFIRMED,
                    message + " Notification could not be sent.", a, false);
        }
    }

    private boolean hasConflict(String gateId, TimePeriod period) {
        return store.findByGate(gateId).stream().anyMatch(a -> a.period().overlaps(period));
    }

    /** Active means the assignment has not ended yet. */
    private int activeCount(String airlineCode, LocalDateTime now) {
        return (int) store.findByAirline(airlineCode).stream()
                .filter(a -> a.period().end().isAfter(now))
                .count();
    }
}
