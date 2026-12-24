package com.airport.legacy;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GateCoordinator {
    private final List<GateAssignment> assignments = new ArrayList<>();

    // SMELL S-1: returns the internal mutable list (encapsulation leak).
    public List<GateAssignment> getAssignments() {
        return assignments;
    }

    // SMELL S-6: validation, rules, storage and printing are mixed in one method.
    // SMELL S-7: returns only true/false, so the caller cannot tell why it failed.
    public boolean assign(String flightRef, String airlineCode, String gateId,
                          LocalDateTime start, LocalDateTime end, String tier) {
        // SMELL S-3: no check that start is before end.
        long minutes = Duration.between(start, end).toMinutes();
        int count = 0;
        for (GateAssignment a : assignments) {
            if (a.airlineCode.equals(airlineCode)) {
                count++;
            }
        }
        // SMELL S-5: tier limits and messages are hard-coded here.
        if (tier.equals("STANDARD")) {
            if (minutes > 180) {
                System.out.println("Too long for Standard");
                return false;
            }
            if (count >= 3) {
                System.out.println("Standard quota reached");
                return false;
            }
        } else {
            if (minutes > 360) {
                System.out.println("Too long for Priority");
                return false;
            }
            if (count >= 6) {
                System.out.println("Priority quota reached");
                return false;
            }
        }
        for (GateAssignment a : assignments) {
            // SMELL S-4: <= and >= wrongly reject back-to-back flights.
            if (a.gateId.equals(gateId) && !start.isAfter(a.end) && !end.isBefore(a.start)) {
                System.out.println("Gate conflict");
                return false;
            }
        }
        assignments.add(new GateAssignment(flightRef, airlineCode, gateId, start, end));
        System.out.println("Assigned " + flightRef + " to " + gateId);
        return true;
    }
}
