package com.airport.gate;

import java.time.LocalDateTime;
import java.util.Objects;

/** All the data of one request, instead of many loose parameters. */
public record AssignmentRequest(String flightRef, String airlineCode, String gateId,
                                LocalDateTime start, LocalDateTime end, AirlineTier tier) {
    public AssignmentRequest {
        Text.requireNonBlank(flightRef, "Flight reference");
        Text.requireNonBlank(airlineCode, "Airline code");
        Text.requireNonBlank(gateId, "Gate ID");
        Objects.requireNonNull(tier, "Tier is required.");
    }
}
