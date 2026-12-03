package com.capstone.project.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.capstone.project.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(com.capstone.project.entity.Role role);
}
