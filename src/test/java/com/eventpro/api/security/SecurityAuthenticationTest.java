package com.eventpro.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void anonymousUserCanAccessPublicEventCatalogue() throws Exception {
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousUserCannotAccessProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Basic realm=\"EventPro\""))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication is required or credentials are invalid"))
                .andExpect(jsonPath("$.path").value("/api/users"));
    }

    @Test
    void validBasicCredentialsAllowAuthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic("admin", "Admin@123")))
                .andExpect(status().isOk());
    }

    @Test
    void invalidPasswordReturnsUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic("admin", "wrong")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"));
    }

    @Test
    void unknownUsernameReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic("unknown", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedAuthorizationHeaderIsRejected() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Basic malformed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedRequestDoesNotReuseAPreviousSession() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic("admin", "Admin@123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void developmentPasswordsAreEncodedWithBcrypt() {
        UserDetails admin = userDetailsService.loadUserByUsername("admin");

        assertThat(admin.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("Admin@123", admin.getPassword())).isTrue();
    }
}
