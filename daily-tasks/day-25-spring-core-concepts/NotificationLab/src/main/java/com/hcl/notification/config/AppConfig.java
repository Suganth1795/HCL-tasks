package com.hcl.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Java-based Spring IoC Configuration combining @ComponentScan and explicit @Bean registration.
 */
@Configuration
@ComponentScan(basePackages = "com.hcl.notification")
public class AppConfig {

    @Bean
    public MessageFormatter messageFormatter() {
        System.out.println("[LIFECYCLE] AppConfig: Creating @Bean MessageFormatter");
        return new MessageFormatter("[HCL-NOTIFY] ");
    }
}
