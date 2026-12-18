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
import org.junit.jupiter.api.BeforeEach;
import com.eventpro.api.model.Client;
import com.eventpro.api.model.enums.UserType;

import static org.assertj.core.api.Assertions.assertThat;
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
    @Autowired private com.eventpro.api.repository.UserRepository userRepository;
    @Autowired private JwtService jwtService;
    private String adminToken;

    @BeforeEach
    void setUpUser() {
        userRepository.deleteAll();
        Client admin = new Client();
        admin.setName("Admin");
        admin.setEmail("admin");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setRole(UserType.ADMIN);
        admin.setActive(true);
        admin = (Client) userRepository.save(admin);
        adminToken = jwtService.generateAccessToken(admin);
    }

    @Test
    void anonymousUserCanAccessPublicEventCatalogue() throws Exception {
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousUserCannotAccessProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication is required or credentials are invalid"))
                .andExpect(jsonPath("$.path").value("/api/users"));
    }

    @Test
    void validBasicCredentialsAllowAuthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void invalidPasswordReturnsUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer malformed"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void unknownUsernameReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer unknown"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedAuthorizationHeaderIsRejected() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Basic malformed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedRequestDoesNotReuseAPreviousSession() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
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
