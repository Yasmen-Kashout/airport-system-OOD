package com.airport.gate;

import java.time.Duration;
import java.time.LocalDateTime;

/** A half-open [start, end) time window. An invalid one cannot exist (fixes S-3, S-4). */
public record TimePeriod(LocalDateTime start, LocalDateTime end) {
    public TimePeriod {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("Start must be before end.");
        }
    }

    public boolean overlaps(TimePeriod other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public long lengthInMinutes() {
        return Duration.between(start, end).toMinutes();
    }
}
