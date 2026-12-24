package com.airport.gate;

/**
 * Rules of one airline tier (fixes S-5).
 * Contract: period is valid and activeCount is 0 or more. Always returns a decision,
 * never throws, and has no side effects. Duration is checked before quota.
 */
public interface GatePolicy {
    PolicyDecision evaluate(TimePeriod period, int activeCount);
}
