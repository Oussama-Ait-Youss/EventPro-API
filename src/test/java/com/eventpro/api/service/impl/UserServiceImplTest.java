package com.eventpro.api.service.impl;

import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.dto.user.UserUpdateRequest;
import com.eventpro.api.exception.EmailAlreadyExistsException;
import com.eventpro.api.mapper.UserMapper;
import com.eventpro.api.model.Client;
import com.eventpro.api.model.Organizer;
import com.eventpro.api.model.User;
import com.eventpro.api.model.enums.UserType;
import com.eventpro.api.repository.UserRepository;
import com.eventpro.api.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldReturnOnlyActiveUsers() {
        Client active = new Client();
        active.setActive(true);
        Client inactive = new Client();
        inactive.setActive(false);
        UserResponse response = new UserResponse();
        when(userRepository.findAll()).thenReturn(List.of(active, inactive));
        when(userMapper.toResponse(active)).thenReturn(response);

        assertEquals(List.of(response), userService.getAllUsers());
        verify(userMapper, never()).toResponse(inactive);
    }

    @Test
    void shouldDeactivateAndRestoreUser() {
        Client user = new Client();
        user.setActive(true);
        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(new UserResponse());

        userService.deleteUser(4L);
        assertFalse(user.isActive());

        userService.restoreUser(4L);
        assertTrue(user.isActive());
    }

    @Test
    void shouldUpdateUserAndSaveChangedDetails() {
        Client user = new Client();
        user.setEmail("old@example.com");
        UserUpdateRequest request = new UserUpdateRequest();
        request.setNom("Updated Name");
        request.setEmail("new@example.com");
        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(new UserResponse());

        userService.updateUser(4L, request);

        assertEquals("Updated Name", user.getName());
        assertEquals("new@example.com", user.getEmail());
        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectUpdateWhenEmailBelongsToAnotherUser() {
        Client user = new Client();
        user.setEmail("old@example.com");
        UserUpdateRequest request = new UserUpdateRequest();
        request.setNom("Updated Name");
        request.setEmail("taken@example.com");
        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCase("taken@example.com")).thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.updateUser(4L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectUpdatingMissingUser() {
        when(userRepository.findById(4L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateUser(4L, new UserUpdateRequest())
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldRegisterClientFromJwtClaims() {
        Jwt jwt = registrationToken("keycloak-client", "client@example.com", "A Client", "CLIENT");
        UserResponse response = new UserResponse();
        when(userRepository.findByKeycloakId("keycloak-client")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("client@example.com")).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(Client.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userMapper.toResponse(any(Client.class))).thenReturn(response);

        UserService.RegistrationResult result = userService.registerUser(jwt);

        assertTrue(result.created());
        assertSame(response, result.user());
        var savedUser = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(savedUser.capture());
        assertInstanceOf(Client.class, savedUser.getValue());
        assertEquals("A Client", savedUser.getValue().getName());
        assertEquals("client@example.com", savedUser.getValue().getEmail());
        assertEquals("keycloak-client", savedUser.getValue().getKeycloakId());
        assertEquals(UserType.CLIENT, savedUser.getValue().getRole());
        assertTrue(savedUser.getValue().isActive());
    }

    @Test
    void shouldRegisterOrganizerFromJwtClaims() {
        Jwt jwt = registrationToken("keycloak-organizer", "organizer@example.com", "An Organizer", "ORGANISATEUR");
        when(userRepository.findByKeycloakId("keycloak-organizer")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("organizer@example.com")).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(Organizer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userMapper.toResponse(any(Organizer.class))).thenReturn(new UserResponse());

        UserService.RegistrationResult result = userService.registerUser(jwt);

        assertTrue(result.created());
        var savedUser = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(savedUser.capture());
        assertInstanceOf(Organizer.class, savedUser.getValue());
        assertEquals(UserType.ORGANISATEUR, savedUser.getValue().getRole());
    }

    @Test
    void shouldReturnExistingUserWithoutCreatingDuplicate() {
        Client existingUser = new Client();
        existingUser.setKeycloakId("keycloak-client");
        when(userRepository.findByKeycloakId("keycloak-client")).thenReturn(Optional.of(existingUser));
        when(userMapper.toResponse(existingUser)).thenReturn(new UserResponse());

        UserService.RegistrationResult result = userService.registerUser(
                registrationToken("keycloak-client", "client@example.com", "A Client", "CLIENT")
        );

        assertFalse(result.created());
        verify(userRepository, never()).saveAndFlush(any(User.class));
        verify(userRepository, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    void shouldRejectEmailOwnedByDifferentKeycloakAccount() {
        Client existingUser = new Client();
        existingUser.setKeycloakId("another-keycloak-account");
        when(userRepository.findByKeycloakId("keycloak-client")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("client@example.com")).thenReturn(Optional.of(existingUser));

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.registerUser(
                        registrationToken("keycloak-client", "client@example.com", "A Client", "CLIENT")
                )
        );
        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void shouldRejectAdminAndUnsupportedTokenRoles() {
        ResponseStatusException adminException = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(
                        registrationToken("admin-id", "admin@example.com", "An Admin", "ADMIN")
                )
        );
        assertEquals(HttpStatus.FORBIDDEN, adminException.getStatusCode());

        Jwt unsupportedRole = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("other-id")
                .claim("realm_access", Map.of("roles", List.of("default-role")))
                .build();
        ResponseStatusException unsupportedException = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(unsupportedRole)
        );
        assertEquals(HttpStatus.FORBIDDEN, unsupportedException.getStatusCode());
        verifyNoInteractions(userRepository);
    }

    private Jwt registrationToken(String subject, String email, String name, String role) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(subject)
                .claim("email", email)
                .claim("name", name)
                .claim("realm_access", Map.of("roles", List.of(role)))
                .build();
    }
}
