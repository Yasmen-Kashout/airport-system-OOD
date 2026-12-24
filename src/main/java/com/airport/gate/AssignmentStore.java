package com.airport.gate;

import java.util.List;

public interface AssignmentStore {
    void save(GateAssignment assignment);
    List<GateAssignment> findByGate(String gateId);
    List<GateAssignment> findByAirline(String airlineCode);
}
