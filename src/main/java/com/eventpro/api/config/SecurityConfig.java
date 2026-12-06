package com.eventpro.api.config;

import com.eventpro.api.security.RestAccessDeniedHandler;
import com.eventpro.api.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Disabled only for this stateless HTTP Basic API POC with non-browser API clients.
                // Stateless authentication does not prevent CSRF; browser-based Basic Auth would require reconsideration.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .formLogin(form -> form.disable())
                .rememberMe(remember -> remember.disable())
                .httpBasic(basic -> basic
                        .realmName("EventPro")
                        .authenticationEntryPoint(authenticationEntryPoint))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/events",
                                "/api/promotions",
                                "/home",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/register").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/events/organizers/**",
                                "/api/events/*/ticket-categories",
                                "/api/ticket-categories",
                                "/api/promotions/organizers/**")
                        .hasRole("ORGANIZER")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/events/organizers/**",
                                "/api/promotions/organizers/**")
                        .hasRole("ORGANIZER")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/promotions/**")
                        .hasRole("ORGANIZER")

                        .requestMatchers("/api/clients/*/reservations/**",
                                "/api/payments/**")
                        .hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST, "/api/payments/*/refunds")
                        .hasRole("CLIENT")
                        .requestMatchers(HttpMethod.GET, "/api/payments/*/refunds")
                        .hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST,
                                "/api/refunds/*/approve",
                                "/api/refunds/*/reject")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .anyRequest().authenticated());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
