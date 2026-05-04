package com.mishealhomes.backend.auth.application;

import com.mishealhomes.backend.auth.api.AuthResponse;
import com.mishealhomes.backend.auth.api.SignInRequest;
import com.mishealhomes.backend.auth.api.SignUpRequest;
import com.mishealhomes.backend.auth.domain.User;
import com.mishealhomes.backend.auth.domain.UserRepository;
import com.mishealhomes.backend.common.api.ConflictException;
import com.mishealhomes.backend.common.api.UnauthorizedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse signUp(SignUpRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists.");
        }

        User user = new User(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password())
        );

        User savedUser = userRepository.save(user);

        return AuthResponse.from(savedUser, "Account created successfully");
    }

    @Transactional(readOnly = true)
    public AuthResponse signIn(SignInRequest request) {
        String email = normalizeEmail(request.email());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        return AuthResponse.from(user, "Sign in successful");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
