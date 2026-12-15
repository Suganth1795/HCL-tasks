package com.hcl.springboot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalizes 3 application settings bound from application-{profile}.yml.
 */
@ConfigurationProperties(prefix = "app.settings")
public record AppSettingsProperties(
        String environmentName,
        int maxRetryAttempts,
        String featureBanner
) {
}
