package com.eventpro.api.service;

import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.dto.user.UserUpdateRequest;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long userId, UserUpdateRequest request);
    UserResponse deleteUser(Long userId);
    UserResponse restoreUser(Long userId);
    RegistrationResult registerUser(Jwt jwt);

    record RegistrationResult(UserResponse user, boolean created) {
    }

}
