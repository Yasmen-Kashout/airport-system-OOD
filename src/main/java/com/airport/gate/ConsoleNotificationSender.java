package com.airport.gate;

public final class ConsoleNotificationSender implements NotificationSender {
    @Override
    public void send(GateNotice notice) {
        System.out.println("NOTICE: " + notice.flightRef() + " at " + notice.gateId()
                + " from " + notice.period().start() + " to " + notice.period().end());
    }
}
