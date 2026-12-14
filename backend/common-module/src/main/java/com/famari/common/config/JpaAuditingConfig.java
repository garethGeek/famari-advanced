package com.famari.common.config;

import com.famari.common.security.LoggedUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Fills BaseEntity.createdBy / updatedBy with the logged-in user's email ("SYSTEM" when anonymous)
 * and createdAt / updatedAt with the current time.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorAware(LoggedUser loggedUser) {
        return () -> Optional.of(loggedUser.getUsername());
    }
}
