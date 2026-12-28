
package com.eventpro.api.service.impl;

import com.eventpro.api.model.enums.UserType;
import com.eventpro.api.service.KeycloakAdminService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

@Service
public class KeycloakAdminServiceImpl implements KeycloakAdminService {

    private final RestClient restClient;
    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakAdminServiceImpl(
            RestClient.Builder restClientBuilder,
            @Value("${keycloak.admin.server-url}") String serverUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret
    ) {
        this.restClient = restClientBuilder
                .baseUrl(serverUrl)
                .build();

        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Override
    public String createUser(
            String name,
            String email,
            String password,
            UserType userType
    ) {
        validatePublicRole(userType);

        String accessToken = getAdminAccessToken();

        // 1. Build Keycloak user representation.
        Map<String, Object> userRepresentation = Map.of(
                "username", email,
                "email", email,
                "firstName", name,
                "enabled", true,
                "emailVerified", false,
                "credentials", List.of(
                        Map.of(
                                "type", "password",
                                "value", password,
                                "temporary", false
                        )
                )
        );

        // 2. Create user in Keycloak.
        String location;

        try {
            var response = restClient.post()
                    .uri("/admin/realms/{realm}/users", realm)
                    .header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userRepresentation)
                    .retrieve()
                    .toBodilessEntity();

            location = response.getHeaders()
                    .getFirst(HttpHeaders.LOCATION);

        } catch (RestClientResponseException exception) {
            throw new IllegalStateException(
                    "Keycloak user creation failed. HTTP status: "
                            + exception.getStatusCode(),
                    exception
            );
        }

        if (location == null || location.isBlank()) {
            throw new IllegalStateException(
                    "Keycloak created the user but did not return its ID."
            );
        }

        String keycloakUserId = location.substring(
                location.lastIndexOf('/') + 1
        );

        // 3. Assign the corresponding realm role.
        try {
            assignRealmRole(keycloakUserId, userType);

        } catch (RuntimeException exception) {

            // Compensating cleanup if role assignment fails.
            try {
                deleteUserWithToken(accessToken, keycloakUserId);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw new IllegalStateException(
                    "Keycloak user was created, but role assignment failed.",
                    exception
            );
        }

        return keycloakUserId;
    }

    @Override
    public void deleteUser(String keycloakUserId) {
        if (keycloakUserId == null || keycloakUserId.isBlank()) {
            return;
        }

        String accessToken = getAdminAccessToken();
        deleteUserWithToken(accessToken, keycloakUserId);
    }

    private String getAdminAccessToken() {

        MultiValueMap<String, String> formData =
                new LinkedMultiValueMap<>();

        formData.add("grant_type", "client_credentials");
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);

        Map<String, Object> tokenResponse = restClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formData)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        if (tokenResponse == null
                || tokenResponse.get("access_token") == null) {
            throw new IllegalStateException(
                    "Keycloak did not return an access token."
            );
        }

        return tokenResponse.get("access_token").toString();
    }

    private void assignRealmRole(
            String keycloakUserId,
            UserType userType
    ) {

        String roleName = userType.name();
        String accessToken = getAdminAccessToken();

        // 1. Retrieve the realm role from Keycloak.
        Map<String, Object> roleRepresentation = restClient.get()
                .uri("/admin/realms/{realm}/roles/{roleName}",
                        realm, roleName)
                .header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        if (roleRepresentation == null
                || roleRepresentation.get("id") == null) {
            throw new IllegalStateException(
                    "Could not retrieve Keycloak realm role: " + roleName
            );
        }

        // 2. Assign the role to the newly created user.
        restClient.post()
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm",
                        realm, keycloakUserId)
                .header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(roleRepresentation))
                .retrieve()
                .toBodilessEntity();
    }

    private void deleteUserWithToken(
            String accessToken,
            String keycloakUserId
    ) {
        restClient.delete()
                .uri(
                        "/admin/realms/{realm}/users/{userId}",
                        realm,
                        keycloakUserId
                )
                .header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
                .retrieve()
                .toBodilessEntity();
    }

    private void validatePublicRole(UserType userType) {
        if (userType != UserType.CLIENT
                && userType != UserType.ORGANISATEUR) {
            throw new IllegalArgumentException(
                    "Public registration only supports CLIENT and ORGANISATEUR."
            );
        }
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }
}
