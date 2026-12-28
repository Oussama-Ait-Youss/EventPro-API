package com.eventpro.api.service.impl;

import com.eventpro.api.aop.annotation.Auditable;
import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.dto.user.UserUpdateRequest;
import com.eventpro.api.exception.EmailAlreadyExistsException;
import com.eventpro.api.exception.UserNotFoundException;
import com.eventpro.api.mapper.UserMapper;
import com.eventpro.api.model.*;
import com.eventpro.api.model.enums.UserType;
import com.eventpro.api.repository.UserRepository;
import com.eventpro.api.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final UserRepository userRepository;
    private final UserMapper userMapper;



    @Override
    @Transactional
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .filter(c->c.isActive() == true)
                .map(userMapper::toResponse)
                .toList();
    }


    @Override
    @Transactional
    public UserResponse restoreUser(Long userId){
        User user = userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException("user not found"));

        //change the activity
        user.setActive(true);

        return userMapper.toResponse(user);
    }
    @Override
    @Transactional
    public UserResponse deleteUser(Long userId){
        // fint the user
        User user = userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException("user not found"));

        //change the activity
        user.setActive(false);

        return userMapper.toResponse(user);
    }

    @Auditable(action = "UPDATE", resource = "USER")
    @Override
    @Transactional
    public UserResponse updateUser(Long userId, UserUpdateRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        // Check whether another user already uses the email
        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmailIgnoreCase(request.getEmail())) {

            throw new EmailAlreadyExistsException(
                    "Email already exists"
            );
        }

        user.setName(request.getNom());
        user.setEmail(request.getEmail());

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public RegistrationResult registerUser(Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required.");
        }

        UserType userType = extractRegistrationRole(jwt);
        String keycloakId = requiredClaim(jwt.getSubject());
        String email = requiredClaim(jwt.getClaimAsString("email"));
        String name = requiredClaim(jwt.getClaimAsString("name"));

        var existingByKeycloakId = userRepository.findByKeycloakId(keycloakId);
        if (existingByKeycloakId.isPresent()) {
            return new RegistrationResult(userMapper.toResponse(existingByKeycloakId.get()), false);
        }

        var existingByEmail = userRepository.findByEmailIgnoreCase(email);
        if (existingByEmail.isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists for another account.");
        }

        User user = switch (userType) {
            case CLIENT -> new Client();
            case ORGANISATEUR -> new Organizer();
            case ADMIN -> throw new IllegalStateException("Admin registration is not supported.");
        };
        user.setName(name);
        user.setEmail(email);
        user.setKeycloakId(keycloakId);
        user.setRole(userType);
        user.setActive(true);

        User savedUser = userRepository.saveAndFlush(user);
        return new RegistrationResult(userMapper.toResponse(savedUser), true);
    }

    private UserType extractRegistrationRole(Jwt jwt) {
        Object realmAccessClaim = jwt.getClaim("realm_access");
        if (realmAccessClaim instanceof Map<?, ?> realmAccess
                && realmAccess.get("roles") instanceof Collection<?> roles) {
            if (roles.contains(UserType.ADMIN.name())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Administrators cannot use public registration."
                );
            }
            if (roles.contains(UserType.CLIENT.name())) {
                return UserType.CLIENT;
            }
            if (roles.contains(UserType.ORGANISATEUR.name())) {
                return UserType.ORGANISATEUR;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "The authenticated account does not have a supported registration role."
        );
    }

    private String requiredClaim(String claim) {
        if (claim == null || claim.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "A required user claim is missing from the access token."
            );
        }
        return claim.trim();
    }
}
