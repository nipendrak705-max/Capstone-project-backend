package com.capstone.project.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.capstone.project.dto.RegisterRequest;
import com.capstone.project.dto.UserResponse;
import com.capstone.project.service.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {
    private final AdminService service;
    public AdminController(AdminService service) { this.service = service; }

    @GetMapping("/users")
    public java.util.List<UserResponse> listUsers() {
        return service.listUsers();
    }

    @PostMapping("/organisers")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createOrganiser(@Valid @RequestBody RegisterRequest request) {
        return service.createOrganiser(request);
    }
}
