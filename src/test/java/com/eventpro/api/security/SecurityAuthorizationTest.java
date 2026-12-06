package com.eventpro.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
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

    @Test
    void publicRegistrationRemainsAccessible() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publicPromotionsRemainAccessible() throws Exception {
        mockMvc.perform(get("/api/promotions"))
                .andExpect(status().isOk());
    }

    @Test
    void organizerCanCreateEventButClientCannot() throws Exception {
        mockMvc.perform(post("/api/events/organizers/1")
                        .with(httpBasic("organisateur", "Orga@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/events/organizers/1")
                        .with(httpBasic("client", "Client@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void clientCanCreateReservationButOrganizerCannot() throws Exception {
        mockMvc.perform(post("/api/clients/1/reservations")
                        .with(httpBasic("client", "Client@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/clients/1/reservations")
                        .with(httpBasic("organisateur", "Orga@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessUserAdministration() throws Exception {
        mockMvc.perform(get("/api/users")
                        .with(httpBasic("admin", "Admin@123")))
                .andExpect(status().isOk());
    }

    @Test
    void controlAgentAndClientAccessCheckIsAuthenticatedAndRoleBased() throws Exception {
        mockMvc.perform(patch("/api/clients/1/reservations/1/cancel")
                        .with(httpBasic("agent", "Agent@123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users")
                        .with(httpBasic("organisateur", "Orga@123")))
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
