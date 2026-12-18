package com.eventpro.api.service;

import com.eventpro.api.dto.auth.AuthResponse;
import com.eventpro.api.dto.auth.LoginRequest;
import com.eventpro.api.dto.auth.RefreshTokenRequest;
import com.eventpro.api.dto.user.UserRegistrationRequest;
import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.exception.EmailAlreadyExistsException;
import com.eventpro.api.mapper.UserMapper;
import com.eventpro.api.model.RefreshToken;
import com.eventpro.api.model.User;
import com.eventpro.api.model.enums.UserType;
import com.eventpro.api.repository.UserRepository;
import com.eventpro.api.security.JwtService;
import com.eventpro.api.security.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository,
                       UserMapper userMapper,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public UserResponse register(UserRegistrationRequest request) {
        if (request.getUserType() == UserType.ADMIN || request.getUserType() == UserType.CONTROL_AGENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Public registration is allowed only for CLIENT and ORGANIZER");
        }
        if (request.getUserType() != UserType.CLIENT && request.getUserType() != UserType.ORGANIZER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden public role");
        }
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = userMapper.toNewUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (DisabledException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is inactive");
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is inactive");
        }
        String refreshToken = refreshTokenService.create(user);
        return new AuthResponse(jwtService.generateAccessToken(user), refreshToken,
                jwtService.getAccessExpirationSeconds());
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenService.findActive(request.getRefreshToken());
        if (stored.getRevokedAt() != null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has been revoked");
        }
        if (stored.getExpiresAt().isBefore(java.time.Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has expired");
        }
        if (!stored.getUser().isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is inactive");
        }
        String newRefreshToken = refreshTokenService.rotate(request.getRefreshToken());
        User user = stored.getUser();
        return new AuthResponse(jwtService.generateAccessToken(user), newRefreshToken,
                jwtService.getAccessExpirationSeconds());
    }

    @Transactional
    public void logout(com.eventpro.api.dto.auth.LogoutRequest request) {
        refreshTokenService.revoke(request.getRefreshToken());
    }
}
