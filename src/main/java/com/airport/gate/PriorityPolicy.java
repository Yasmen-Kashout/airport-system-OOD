package com.airport.gate;

public final class PriorityPolicy implements GatePolicy {
    private static final int MAX_ACTIVE = 6;
    private static final long MAX_MINUTES = 360;

    @Override
    public PolicyDecision evaluate(TimePeriod period, int activeCount) {
        if (period.lengthInMinutes() > MAX_MINUTES) {
            return PolicyDecision.DURATION_EXCEEDED;
        }
        if (activeCount >= MAX_ACTIVE) {
            return PolicyDecision.QUOTA_EXCEEDED;
        }
        return PolicyDecision.ALLOWED;
    }
}
