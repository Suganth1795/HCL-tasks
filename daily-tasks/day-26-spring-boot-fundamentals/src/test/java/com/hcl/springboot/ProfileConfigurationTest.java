package com.hcl.springboot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hcl.springboot.config.AppSettingsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("prod")
class ProfileConfigurationTest {

    @Autowired
    private AppSettingsProperties settings;

    @Test
    void prodProfileBindsExpectedProperties() {
        assertEquals("Production", settings.environmentName());
        assertEquals(2, settings.maxRetryAttempts());
        assertEquals("PROD-LIVE-CLUSTER", settings.featureBanner());
    }
}
