package com.hcl.springboot.service;

import com.hcl.springboot.config.AppSettingsProperties;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class EnvironmentInfoService {

    private final AppSettingsProperties settings;
    private final Environment environment;

    public EnvironmentInfoService(AppSettingsProperties settings, Environment environment) {
        this.settings = settings;
        this.environment = environment;
    }

    public Map<String, Object> getStatusSnapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("application", environment.getProperty("spring.application.name", "spring-boot-fundamentals"));
        snapshot.put("activeProfiles", Arrays.asList(environment.getActiveProfiles()));
        snapshot.put("environmentName", settings.environmentName());
        snapshot.put("maxRetryAttempts", settings.maxRetryAttempts());
        snapshot.put("featureBanner", settings.featureBanner());
        return snapshot;
    }
}
