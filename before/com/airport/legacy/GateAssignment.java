package com.airport.legacy;

import java.time.LocalDateTime;

public class GateAssignment {
    // SMELL S-2: public mutable fields. Anyone can change them after validation.
    public String flightRef;
    public String airlineCode;
    public String gateId;
    public LocalDateTime start;
    public LocalDateTime end;

    public GateAssignment(String flightRef, String airlineCode, String gateId,
                          LocalDateTime start, LocalDateTime end) {
        this.flightRef = flightRef;
        this.airlineCode = airlineCode;
        this.gateId = gateId;
        this.start = start;
        this.end = end;
    }
}
