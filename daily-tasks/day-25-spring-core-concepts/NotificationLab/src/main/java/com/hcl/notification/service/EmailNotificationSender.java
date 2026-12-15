package com.hcl.notification.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * Primary NotificationSender implementation using Email.
 */
@Service("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    public EmailNotificationSender() {
        System.out.println("[LIFECYCLE] EmailNotificationSender: Constructor invoked");
    }

    @PostConstruct
    public void init() {
        System.out.println("[LIFECYCLE] EmailNotificationSender: @PostConstruct -> SMTP pool initialized");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("[LIFECYCLE] EmailNotificationSender: @PreDestroy -> SMTP pool closed");
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public void send(String recipient, String message) {
        System.out.printf("  [EMAIL] To: %-25s | Message: %s%n", recipient, message);
    }
}
