package com.eventpro.api.mapper;

import com.eventpro.api.dto.user.*;
import com.eventpro.api.model.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // =========================================
    // ENTITY -> ROLE-SPECIFIC RESPONSE
    // =========================================

    @Mapping(target = "userType", source = "role")
    AdminResponse toAdminResponse(Admin user);

    @Mapping(target = "userType", source = "role")
    OrganizerResponse toOrganizerResponse(Organizer user);

    @Mapping(target = "userType", source = "role")
    ClientResponse toClientResponse(Client user);

    // =========================================
    // SELECT RESPONSE BASED ON USER SUBTYPE
    // =========================================

    default UserResponse toResponse(User user) {

        if (user == null) {
            return null;
        }

        if (user instanceof Admin admin) {
            return toAdminResponse(admin);
        }

        if (user instanceof Organizer organizer) {
            return toOrganizerResponse(organizer);
        }

        if (user instanceof Client client) {
            return toClientResponse(client);
        }

        throw new IllegalArgumentException(
                "Unsupported user type: " + user.getClass().getName()
        );
    }
}
