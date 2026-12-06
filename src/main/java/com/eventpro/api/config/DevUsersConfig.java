package com.eventpro.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@Profile({"dev", "test"})
public class DevUsersConfig {

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${eventpro.security.dev.admin.username:admin}") String adminUsername,
            @Value("${eventpro.security.dev.admin.password:Admin@123}") String adminPassword,
            @Value("${eventpro.security.dev.organizer.username:organisateur}") String organizerUsername,
            @Value("${eventpro.security.dev.organizer.password:Orga@123}") String organizerPassword,
            @Value("${eventpro.security.dev.control-agent.username:agent}") String controlAgentUsername,
            @Value("${eventpro.security.dev.control-agent.password:Agent@123}") String controlAgentPassword,
            @Value("${eventpro.security.dev.client.username:client}") String clientUsername,
            @Value("${eventpro.security.dev.client.password:Client@123}") String clientPassword) {

        return new InMemoryUserDetailsManager(
                User.withUsername(adminUsername)
                        .password(passwordEncoder.encode(adminPassword))
                        .roles("ADMIN")
                        .build(),
                User.withUsername(organizerUsername)
                        .password(passwordEncoder.encode(organizerPassword))
                        .roles("ORGANIZER")
                        .build(),
                User.withUsername(controlAgentUsername)
                        .password(passwordEncoder.encode(controlAgentPassword))
                        .roles("CONTROL_AGENT")
                        .build(),
                User.withUsername(clientUsername)
                        .password(passwordEncoder.encode(clientPassword))
                        .roles("CLIENT")
                        .build()
        );
    }
}
