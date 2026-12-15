package com.hcl.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SpringBootFundamentalsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootFundamentalsApplication.class, args);
    }
}
