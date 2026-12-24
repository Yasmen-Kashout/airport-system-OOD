package com.airport.gate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/** Composition root and console demo: the only place that creates the parts. */
public final class AirportApp {
    private AirportApp() {}

    public static void main(String[] args) {
        GateAssignmentCoordinator coordinator = new GateAssignmentCoordinator(
                new InMemoryAssignmentStore(),
                new SystemClock(),
                new ConsoleNotificationSender(),
                Map.of(AirlineTier.STANDARD, new StandardPolicy(),
                       AirlineTier.PRIORITY, new PriorityPolicy()));

        LocalDateTime ten = LocalDate.now().plusDays(1).atTime(10, 0);

        assign(coordinator, "FL-101", "AL1", ten, ten.plusHours(1));
        assign(coordinator, "FL-202", "AL2", ten.plusHours(1), ten.plusHours(2));
        assign(coordinator, "FL-303", "AL3", ten.plusMinutes(30), ten.plusMinutes(90));
        System.out.println("G-A1 from 12:00 to 13:00: "
                + coordinator.checkAvailability("G-A1", ten.plusHours(2), ten.plusHours(3)));
    }

    private static void assign(GateAssignmentCoordinator coordinator, String flight, String airline,
                               LocalDateTime start, LocalDateTime end) {
        AssignmentConfirmation result = coordinator.requestAssignment(
                new AssignmentRequest(flight, airline, "G-A1", start, end, AirlineTier.STANDARD));
        System.out.println(result.outcome() + ": " + result.message());
    }
}
