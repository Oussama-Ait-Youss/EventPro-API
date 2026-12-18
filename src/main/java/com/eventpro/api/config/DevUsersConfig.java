package com.eventpro.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile({"dev", "test"})
public class DevUsersConfig {

    @Bean
    public String legacyInMemoryAccountsDisabled() {
        // LEGACY: InMemoryUserDetailsManager and hardcoded accounts were disabled.
        // Database-backed CustomUserDetailsService now authenticates PostgreSQL users.
        return "disabled";
    }
}
