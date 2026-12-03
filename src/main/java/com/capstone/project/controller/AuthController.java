package com.capstone.project.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.capstone.project.dto.AuthResponse;
import com.capstone.project.dto.LoginRequest;
import com.capstone.project.dto.RegisterRequest;
import com.capstone.project.dto.UserResponse;
import com.capstone.project.service.AuthService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return auth.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }
}
