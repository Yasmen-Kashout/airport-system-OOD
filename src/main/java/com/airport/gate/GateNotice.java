package com.airport.gate;

public record GateNotice(String flightRef, String gateId, TimePeriod period) {}
