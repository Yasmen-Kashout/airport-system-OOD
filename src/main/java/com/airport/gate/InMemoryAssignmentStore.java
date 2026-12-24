package com.airport.gate;

import java.util.ArrayList;
import java.util.List;

/** The list is private and only copies leave this class (fixes S-1). */
public final class InMemoryAssignmentStore implements AssignmentStore {
    private final List<GateAssignment> assignments = new ArrayList<>();

    @Override
    public void save(GateAssignment assignment) {
        assignments.add(assignment);
    }

    @Override
    public List<GateAssignment> findByGate(String gateId) {
        return assignments.stream().filter(a -> a.gateId().equals(gateId)).toList();
    }

    @Override
    public List<GateAssignment> findByAirline(String airlineCode) {
        return assignments.stream().filter(a -> a.airlineCode().equals(airlineCode)).toList();
    }
}
