package com.airport.gate;

/** Tells the caller exactly what happened (fixes S-7). assignment is null if rejected. */
public record AssignmentConfirmation(Outcome outcome, String message,
                                     GateAssignment assignment, boolean notificationSent) {
    public enum Outcome {
        CONFIRMED, GATE_CONFLICT, INVALID_PERIOD, PERIOD_IN_PAST, QUOTA_EXCEEDED, DURATION_EXCEEDED
    }

    public boolean isConfirmed() {
        return outcome == Outcome.CONFIRMED;
    }

    static AssignmentConfirmation rejected(Outcome outcome, String message) {
        return new AssignmentConfirmation(outcome, message, null, false);
    }
}
