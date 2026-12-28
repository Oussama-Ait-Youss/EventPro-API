package com.eventpro.api.service.impl;

import com.eventpro.api.aop.annotation.Auditable;
import com.eventpro.api.dto.user.UserRegistrationRequest;
import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.dto.user.UserUpdateRequest;
import com.eventpro.api.exception.EmailAlreadyExistsException;
import com.eventpro.api.exception.UserNotFoundException;
import com.eventpro.api.mapper.UserMapper;
import com.eventpro.api.model.*;
import com.eventpro.api.model.enums.UserType;
import com.eventpro.api.repository.UserRepository;
import com.eventpro.api.service.KeycloakAdminService;
import com.eventpro.api.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.sql.ast.tree.expression.Over;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final KeycloakAdminService keycloakAdminService;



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
    public UserResponse registerUser(UserRegistrationRequest request) {

        // 1. Only CLIENT and ORGANISATEUR can register publicly.
        UserType userType = request.getUserType();

        if (userType != UserType.CLIENT
                && userType != UserType.ORGANISATEUR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Public registration only supports CLIENT and ORGANISATEUR."
            );
        }

        // 2. Check duplicate email.
        String email = request.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        // 3. Create account in Keycloak.
        String keycloakId = keycloakAdminService.createUser(
                request.getName().trim(),
                email,
                request.getPassword(),
                userType
        );

        try {
            // 4. Map request to the correct entity subtype.
            User user = userMapper.toNewUser(request);

            user.setName(request.getName().trim());
            user.setEmail(email);
            user.setRole(userType);
            user.setKeycloakId(keycloakId);
            user.setActive(true);

            // 5. Save application profile in PostgreSQL.
            User savedUser = userRepository.saveAndFlush(user);

            // 6. Return profile without password.
            return userMapper.toResponse(savedUser);

        } catch (RuntimeException exception) {

            // 7. Compensating rollback in Keycloak.
            try {
                keycloakAdminService.deleteUser(keycloakId);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }
}
