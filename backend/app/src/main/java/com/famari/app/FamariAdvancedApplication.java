package com.famari.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Starts the whole system. Every module lives under the com.famari package and is picked up here.
 */
@SpringBootApplication(scanBasePackages = "com.famari", exclude = UserDetailsServiceAutoConfiguration.class)
@EntityScan(basePackages = "com.famari")
@EnableJpaRepositories(basePackages = "com.famari")
@EnableScheduling
@EnableAsync
public class FamariAdvancedApplication {

    public static void main(String[] args) {
        SpringApplication.run(FamariAdvancedApplication.class, args);
    }
}
