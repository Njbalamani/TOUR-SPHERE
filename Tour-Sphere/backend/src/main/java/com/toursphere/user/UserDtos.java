package com.toursphere.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Set;

public final class UserDtos {

    private UserDtos() {
    }

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank @Size(max = 160) String fullName,
            @Size(max = 40) String phone,
            String requestedRole
    ) {
    }

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {
    }

    public record UserDto(
            Long id,
            String email,
            String fullName,
            String phone,
            Set<Role> roles,
            boolean enabled,
            Instant createdAt
    ) {
        public static UserDto from(User user) {
            return new UserDto(user.getId(), user.getEmail(), user.getFullName(), user.getPhone(),
                    user.getRoles(), user.isEnabled(), user.getCreatedAt());
        }
    }

    public record AuthResponse(
            String token,
            String tokenType,
            long expiresIn,
            UserDto user
    ) {
    }
}
