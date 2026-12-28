
package com.eventpro.api.service;

import com.eventpro.api.model.enums.UserType;

public interface KeycloakAdminService {

    /**
     * Creates a user in Keycloak and assigns the requested realm role.
     *
     * @return the Keycloak user ID
     */
    String createUser(
            String name,
            String email,
            String password,
            UserType userType
    );

    /**
     * Deletes a Keycloak user by ID.
     * Used for compensating rollback if database persistence fails.
     */
    void deleteUser(String keycloakUserId);
}
