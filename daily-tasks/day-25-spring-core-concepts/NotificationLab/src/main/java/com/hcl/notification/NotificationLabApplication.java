package com.hcl.notification;

import com.hcl.notification.config.AppConfig;
import com.hcl.notification.scope.PrototypeTraceContext;
import com.hcl.notification.scope.SingletonAuditTracker;
import com.hcl.notification.service.NotificationService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Day 25: Spring Core Concepts - NotificationLab
 * Demonstrates IoC container startup, constructor injection, @Primary vs @Qualifier,
 * @PostConstruct/@PreDestroy lifecycle callbacks, and Singleton vs Prototype scopes.
 */
public class NotificationLabApplication {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("DAY 25: SPRING CORE CONCEPTS - NOTIFICATION LAB");
        System.out.println("================================================================================\n");

        System.out.println("--- 1. Booting Spring AnnotationConfigApplicationContext ---");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        System.out.println("\n--- 2. Testing Constructor Injection (@Primary vs @Qualifier) ---");
        NotificationService notificationService = context.getBean(NotificationService.class);
        notificationService.notifyPrimary("aarav.mehta@hcl.com", "Deployment v2.1 succeeded.");
        notificationService.notifyViaSms("+91-9876543210", "OTP for login is 482910.");

        System.out.println("\n--- 3. Comparing Singleton vs Prototype Bean Scopes ---");
        SingletonAuditTracker s1 = context.getBean(SingletonAuditTracker.class);
        SingletonAuditTracker s2 = context.getBean(SingletonAuditTracker.class);
        System.out.printf("Singleton instance 1 identityHashCode : %d%n", System.identityHashCode(s1));
        System.out.printf("Singleton instance 2 identityHashCode : %d%n", System.identityHashCode(s2));
        System.out.printf("Singleton same reference (s1 == s2)   : %b%n%n", s1 == s2);

        PrototypeTraceContext p1 = context.getBean(PrototypeTraceContext.class);
        PrototypeTraceContext p2 = context.getBean(PrototypeTraceContext.class);
        System.out.printf("Prototype instance 1 (trace=%s) identityHashCode : %d%n", p1.getTraceId(), System.identityHashCode(p1));
        System.out.printf("Prototype instance 2 (trace=%s) identityHashCode : %d%n", p2.getTraceId(), System.identityHashCode(p2));
        System.out.printf("Prototype same reference (p1 == p2)             : %b%n", p1 == p2);

        System.out.println("\n--- 4. Closing ApplicationContext (@PreDestroy callbacks) ---");
        context.close();
        System.out.println("\n================================================================================");
        System.out.println("NotificationLab completed cleanly.");
        System.out.println("================================================================================");
    }
}
