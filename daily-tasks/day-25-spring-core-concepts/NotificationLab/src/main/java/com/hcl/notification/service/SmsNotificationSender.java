package com.hcl.notification.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

/**
 * Secondary NotificationSender implementation using SMS, selected explicitly via @Qualifier("smsSender").
 */
@Service("smsSender")
public class SmsNotificationSender implements NotificationSender {

    public SmsNotificationSender() {
        System.out.println("[LIFECYCLE] SmsNotificationSender: Constructor invoked");
    }

    @PostConstruct
    public void init() {
        System.out.println("[LIFECYCLE] SmsNotificationSender: @PostConstruct -> SMS gateway client ready");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("[LIFECYCLE] SmsNotificationSender: @PreDestroy -> SMS gateway disconnected");
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public void send(String recipient, String message) {
        System.out.printf("  [SMS]   To: %-25s | Message: %s%n", recipient, message);
    }
}
