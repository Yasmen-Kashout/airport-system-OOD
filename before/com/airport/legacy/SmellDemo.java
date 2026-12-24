package com.airport.legacy;

import java.time.LocalDateTime;

/** Shows the bugs that the smells cause in the old code. */
public class SmellDemo {
    public static void main(String[] args) {
        GateCoordinator c = new GateCoordinator();
        LocalDateTime ten = LocalDateTime.of(2026, 12, 14, 10, 0);

        c.assign("FL-101", "AL1", "G-A1", ten, ten.plusHours(1), "STANDARD");

        System.out.println("-- S-4: back-to-back flight is wrongly rejected");
        c.assign("FL-202", "AL2", "G-A1", ten.plusHours(1), ten.plusHours(2), "STANDARD");

        System.out.println("-- S-3: end before start is accepted");
        c.assign("FL-303", "AL3", "G-A2", ten, ten.minusHours(1), "STANDARD");

        System.out.println("-- S-2: a stored record can be changed");
        c.getAssignments().get(0).gateId = "G-Z9";
        System.out.println("FL-101 is now at " + c.getAssignments().get(0).gateId);

        System.out.println("-- S-1: any caller can wipe the schedule");
        c.getAssignments().clear();
        System.out.println("Assignments left: " + c.getAssignments().size());
    }
}
