package com.hcl.notification.scope;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.UUID;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Prototype-scoped bean: Spring creates a brand new instance on every getBean() call.
 * Note: Spring invokes @PostConstruct on prototype beans, but does NOT manage @PreDestroy for them.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeTraceContext {

    private final String traceId = UUID.randomUUID().toString().substring(0, 8);

    public PrototypeTraceContext() {
        System.out.println("[LIFECYCLE] PrototypeTraceContext: Constructor invoked (traceId="
                + traceId + ", identity=" + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void init() {
        System.out.println("[LIFECYCLE] PrototypeTraceContext: @PostConstruct for traceId=" + traceId);
    }

    @PreDestroy
    public void destroy() {
        // Spring does NOT call @PreDestroy for prototype-scoped beans.
        System.out.println("[LIFECYCLE] PrototypeTraceContext: @PreDestroy for traceId=" + traceId);
    }

    public String getTraceId() {
        return traceId;
    }
}
