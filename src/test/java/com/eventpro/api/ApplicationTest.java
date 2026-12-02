package com.eventpro.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationTest {
    @Test
    void shouldCreateServletApplicationBuilder() {
        ServletInitializer initializer = new ServletInitializer();
        SpringApplicationBuilder builder = initializer.configure(
                new SpringApplicationBuilder(EventproApplication.class));
        assertThat(builder).isNotNull();
        assertThat(new EventproApplication()).isNotNull();
    }
}
