package com.hcl.notification.scope;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Default Spring Singleton bean: one shared instance per ApplicationContext.
 */
@Component
public class SingletonAuditTracker {

    public SingletonAuditTracker() {
        System.out.println("[LIFECYCLE] SingletonAuditTracker: Constructor invoked (identity="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void init() {
        System.out.println("[LIFECYCLE] SingletonAuditTracker: @PostConstruct");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[LIFECYCLE] SingletonAuditTracker: @PreDestroy");
    }
}
