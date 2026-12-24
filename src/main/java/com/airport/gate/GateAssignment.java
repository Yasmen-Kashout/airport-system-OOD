package com.airport.gate;

import java.util.Objects;

/** Immutable record of one confirmed assignment (fixes S-2). */
public record GateAssignment(String flightRef, String airlineCode, String gateId,
                             TimePeriod period, AirlineTier tier) {
    public GateAssignment {
        Text.requireNonBlank(flightRef, "Flight reference");
        Text.requireNonBlank(airlineCode, "Airline code");
        Text.requireNonBlank(gateId, "Gate ID");
        Objects.requireNonNull(period, "Period is required.");
        Objects.requireNonNull(tier, "Tier is required.");
    }
}
