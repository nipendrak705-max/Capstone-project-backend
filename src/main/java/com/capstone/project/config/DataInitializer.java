package com.capstone.project.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.capstone.project.entity.Role;
import com.capstone.project.entity.User;
import com.capstone.project.repository.UserRepository;


@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner createInitialAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${app.admin.name:}") String name,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {
        return args -> {
            if (email != null && !email.isBlank() && password != null && !password.isBlank()
                    && !users.existsByEmail(email.trim().toLowerCase())) {
                User admin = new User();
                admin.setName(name == null || name.isBlank() ? "Super Admin" : name);
                admin.setEmail(email.trim().toLowerCase());
                admin.setPasswordHash(encoder.encode(password));
                admin.setRole(Role.SUPER_ADMIN);
                users.save(admin);
                System.out.println("Initial Super Admin account created.");
            }
        };
    }
}
