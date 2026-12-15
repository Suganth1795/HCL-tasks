package com.hcl.notification.config;

/**
 * Simple helper bean registered via @Bean in @Configuration.
 */
public class MessageFormatter {
    private final String prefix;

    public MessageFormatter(String prefix) {
        this.prefix = prefix;
    }

    public String format(String channel, String message) {
        return String.format("%s[%s] %s", prefix, channel, message);
    }
}
