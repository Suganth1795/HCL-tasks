package com.hcl.springboot.runner;

import com.hcl.springboot.service.EnvironmentInfoService;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Logs externalized @ConfigurationProperties values at startup to verify active profile switching.
 */
@Component
public class StartupConfigLogger implements CommandLineRunner {

    private final EnvironmentInfoService infoService;

    public StartupConfigLogger(EnvironmentInfoService infoService) {
        this.infoService = infoService;
    }

    @Override
    public void run(String... args) {
        Map<String, Object> snapshot = infoService.getStatusSnapshot();
        System.out.println("================================================================================");
        System.out.println("DAY 26: SPRING BOOT FUNDAMENTALS - ACTIVE CONFIGURATION");
        System.out.println("================================================================================");
        snapshot.forEach((k, v) -> System.out.printf("  %-20s : %s%n", k, v));
        System.out.println("================================================================================");
    }
}
