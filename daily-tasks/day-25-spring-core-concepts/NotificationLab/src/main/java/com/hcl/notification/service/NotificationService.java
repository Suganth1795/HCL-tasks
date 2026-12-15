package com.hcl.notification.service;

import com.hcl.notification.config.MessageFormatter;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Coordinates notifications using strict Constructor Injection ONLY.
 * Demonstrates @Primary resolution vs explicit @Qualifier selection.
 */
@Service
public class NotificationService {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;
    private final MessageFormatter formatter;

    public NotificationService(
            NotificationSender primarySender,
            @Qualifier("smsSender") NotificationSender smsSender,
            MessageFormatter formatter
    ) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
        this.formatter = formatter;
        System.out.println("[LIFECYCLE] NotificationService: Constructor injection completed ("
                + "primary=" + primarySender.channel() + ", qualified=" + smsSender.channel() + ")");
    }

    @PostConstruct
    public void onReady() {
        System.out.println("[LIFECYCLE] NotificationService: @PostConstruct -> Service ready");
    }

    @PreDestroy
    public void onShutdown() {
        System.out.println("[LIFECYCLE] NotificationService: @PreDestroy -> Service shutting down");
    }

    public void notifyPrimary(String recipient, String rawMessage) {
        primarySender.send(recipient, formatter.format(primarySender.channel(), rawMessage));
    }

    public void notifyViaSms(String recipient, String rawMessage) {
        smsSender.send(recipient, formatter.format(smsSender.channel(), rawMessage));
    }
}
