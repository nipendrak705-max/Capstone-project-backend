package com.capstone.project.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capstone.project.dto.AuthResponse;
import com.capstone.project.dto.LoginRequest;
import com.capstone.project.dto.RegisterRequest;
import com.capstone.project.dto.UserResponse;
import com.capstone.project.entity.Role;
import com.capstone.project.entity.User;
import com.capstone.project.repository.UserRepository;
import com.capstone.project.security.JwtService;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password()));

        if (users.count() == 0) {
            user.setRole(Role.SUPER_ADMIN);
        } else if (request.role() == Role.SUPER_ADMIN) {
            throw new IllegalArgumentException("SUPER_ADMIN already exists");
        } else {
            user.setRole(request.role() != null ? request.role() : Role.PARTICIPANT);
        }

        return UserResponse.from(users.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = users.findByEmail(email).orElseThrow();
        return new AuthResponse(jwtService.generateToken(email), "Bearer",
            user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }
}