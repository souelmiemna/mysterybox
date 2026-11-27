package com.mysterybox.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "Username is required")
            @Size(min = 3, max = 30, message = "Username must be 3-30 characters")
            @Pattern(regexp = "^[A-Za-z0-9_.-]+$", message = "Only letters, digits, _ . - are allowed")
            String username,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,
            @NotBlank(message = "Please confirm your password") String confirmPassword) {}

    public record LoginRequest(
            @NotBlank(message = "Username is required") String username,
            @NotBlank(message = "Password is required") String password) {}

    /** Never contains the password. */
    public record UserDto(Long id, String username, String email, String role, int totalScore) {}

    public record AuthResponse(String token, UserDto user) {}
}
