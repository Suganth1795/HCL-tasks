package com.hcl.notification.service;

/**
 * Contract for sending notifications across delivery channels.
 */
public interface NotificationSender {
    String channel();

    void send(String recipient, String message);
}
