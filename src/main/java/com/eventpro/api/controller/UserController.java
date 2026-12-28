package com.eventpro.api.controller;


import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.dto.user.UserUpdateRequest;
import com.eventpro.api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {



    private final UserService userService;


    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }



    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request) {

        return ResponseEntity.ok(
                userService.updateUser(userId, request)
        );
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<UserResponse> deleteUser( @PathVariable Long userId){
        return ResponseEntity.ok(userService.deleteUser(userId));
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<UserResponse> restoreUser( @PathVariable Long userId){
        return ResponseEntity.ok(userService.restoreUser(userId));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @AuthenticationPrincipal Jwt jwt) {

        UserService.RegistrationResult result = userService.registerUser(jwt);

        return ResponseEntity
                .status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.user());
    }
}
