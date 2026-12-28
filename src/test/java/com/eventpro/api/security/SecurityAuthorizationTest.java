package com.eventpro.api.security;

import com.eventpro.api.model.Client;
import com.eventpro.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void registrationRequiresAnAuthenticatedToken() throws Exception {
        mockMvc.perform(post("/api/users/register"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clientCanSynchronizeAndRepeatRegistrationWithoutCreatingDuplicates() throws Exception {
        String subject = "registration-client-sub";
        var token = jwt()
                .jwt(jwt -> jwt.claim("sub", subject)
                        .claim("email", "registration-client@example.com")
                        .claim("name", "Registration Client")
                        .claim("realm_access", Map.of("roles", List.of("CLIENT"))))
                .authorities(new SimpleGrantedAuthority("ROLE_CLIENT"));

        mockMvc.perform(post("/api/users/register").with(token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Registration Client"))
                .andExpect(jsonPath("$.userType").value("CLIENT"));

        mockMvc.perform(post("/api/users/register").with(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userType").value("CLIENT"));

        Client client = (Client) userRepository.findByKeycloakId(subject).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("registration-client@example.com", client.getEmail());
        org.junit.jupiter.api.Assertions.assertEquals(subject, client.getKeycloakId());
    }

    @Test
    void adminCannotUsePublicRegistration() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .with(jwt()
                                .jwt(jwt -> jwt.claim("sub", "registration-admin-sub")
                                        .claim("email", "registration-admin@example.com")
                                        .claim("name", "Registration Admin")
                                        .claim("realm_access", Map.of("roles", List.of("ADMIN"))))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void promotionsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/promotions"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void organizerCanCreateEventButClientCannot() throws Exception {
        mockMvc.perform(post("/api/events/organizers/1")
                        .with(user("organisateur").roles("ORGANISATEUR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/events/organizers/1")
                        .with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void clientCanCreateReservationButOrganizerCannot() throws Exception {
        mockMvc.perform(post("/api/clients/1/reservations")
                        .with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/clients/1/reservations")
                        .with(user("organisateur").roles("ORGANISATEUR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessUserAdministration() throws Exception {
        mockMvc.perform(get("/api/users")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void organizerCannotAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/users")
                        .with(user("organisateur").roles("ORGANISATEUR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowedOriginAndPreflightAreHandled() throws Exception {
        mockMvc.perform(options("/api/events")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void unauthorizedOriginIsRejectedByCors() throws Exception {
        mockMvc.perform(options("/api/events")
                        .header("Origin", "https://example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
