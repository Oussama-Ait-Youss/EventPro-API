package com.eventpro.api.model;


import com.eventpro.api.model.enums.UserType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor (access = AccessLevel.PROTECTED)
public abstract class User {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;



    @Column (name = "name")
    private String name;


    @Column (name = "email")
    private String email;


    @Column(name = "is_active", nullable = false)
    private boolean active = true;


    @Column(name = "keycloak_id", unique = true)
    private String keycloakId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private UserType role;

    public boolean matchesIdentity(String principal) {
        if (principal == null) {
            return false;
        }
        return principal.equals(keycloakId)
                || (keycloakId == null && email != null && email.equalsIgnoreCase(principal));
    }
}
