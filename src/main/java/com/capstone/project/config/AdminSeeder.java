package com.capstone.project.config;



import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.capstone.project.entity.Role;
import com.capstone.project.entity.User;
import com.capstone.project.repository.UserRepository;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Agar database mein koi SUPER_ADMIN nahi hai, toh automatic create karega
        if (userRepository.countByRole(Role.SUPER_ADMIN) == 0) {
            User admin = new User();
            admin.setName("Super Admin");
            admin.setEmail("admin@xyzevents.com");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.SUPER_ADMIN);
            userRepository.save(admin);
            System.out.println("Default Super Admin created: admin@xyzevents.com / Admin@123");
        }
    }
}
