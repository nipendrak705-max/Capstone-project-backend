package com.capstone.project.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capstone.project.dto.RegisterRequest;
import com.capstone.project.dto.UserResponse;
import com.capstone.project.entity.Role;
import com.capstone.project.entity.User;
import com.capstone.project.repository.UserRepository;


@Service
public class AdminService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AdminService(UserRepository users, PasswordEncoder encoder) {
        this.users = users; this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public java.util.List<UserResponse> listUsers() {
        return users.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }
    
    @Transactional
    public UserResponse createOrganiser(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new IllegalArgumentException("Email is already registered");
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password()));
        user.setRole(Role.ORGANISER);
        return UserResponse.from(users.save(user));
    }
}
