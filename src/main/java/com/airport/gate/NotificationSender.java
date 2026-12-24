package com.airport.gate;

public interface NotificationSender {
    void send(GateNotice notice) throws NotificationException;
}
