package com.mysterybox.service;

import com.mysterybox.dto.AuthDtos.*;
import com.mysterybox.entity.Enums.Role;
import com.mysterybox.entity.User;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.UserRepository;
import com.mysterybox.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authManager, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (!req.password().equals(req.confirmPassword()))
            throw ApiException.badRequest("Passwords do not match");
        if (users.existsByUsernameIgnoreCase(req.username()))
            throw ApiException.conflict("This username is already taken");
        if (users.existsByEmailIgnoreCase(req.email()))
            throw ApiException.conflict("This email is already registered");

        User user = new User();
        user.setUsername(req.username().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPassword(encoder.encode(req.password()));   // BCrypt hash
        user.setRole(Role.USER);
        users.save(user);
        return new AuthResponse(jwt.generateToken(user.getUsername()), toDto(user));
    }

    public AuthResponse login(LoginRequest req) {
        // throws BadCredentialsException (handled -> 401) when wrong
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        User user = users.findByUsernameIgnoreCaseOrEmailIgnoreCase(req.username(), req.username())
                .orElseThrow(() -> ApiException.notFound("User not found"));
        return new AuthResponse(jwt.generateToken(user.getUsername()), toDto(user));
    }

    public UserDto me(Long userId) {
        return toDto(users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found")));
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(), u.getTotalScore());
    }
}
