package com.shanick.santander.controller;

import com.shanick.santander.model.User;
import com.shanick.santander.model.UserRole;
import com.shanick.santander.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/create-test-users")
    public ResponseEntity<?> createTestUsers() {
        userRepository.deleteAll();
        
        User admin = new User(
            "admin",
            passwordEncoder.encode("admin123"),
            "admin@sailpoint-demo.com",
            "Admin",
            "User",
            UserRole.ADMIN
        );

        User regularUser = new User(
            "user",
            passwordEncoder.encode("user123"),
            "user@sailpoint-demo.com",
            "Regular",
            "User",
            UserRole.USER
        );

        userRepository.save(admin);
        userRepository.save(regularUser);

        return ResponseEntity.ok("Test users created successfully");
    }
}