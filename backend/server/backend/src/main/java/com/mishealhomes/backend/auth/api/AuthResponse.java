package com.mishealhomes.backend.auth.api;

import com.mishealhomes.backend.auth.domain.User;

public record AuthResponse(
        Long id,
        String fullName,
        String email,
        String message
) {
    public static AuthResponse from(User user, String message) {
        return new AuthResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                message
        );
    }
}
