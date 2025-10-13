package com.shanick.santander.controller;

import com.shanick.santander.dto.JwtAuthResponse;
import com.shanick.santander.dto.LoginRequest;
import com.shanick.santander.model.User;
import com.shanick.santander.repository.UserRepository;
import com.shanick.santander.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    @Value("${jwt.expiration:3600}")
    private Long jwtExpiration;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenUtil jwtTokenUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(401).body("Invalid username or password");
            }
            
            User user = userOpt.get();
            
            if (!user.getIsActive()) {
                return ResponseEntity.status(401).body("User account is disabled");
            }
            
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return ResponseEntity.status(401).body("Invalid username or password");
            }
            
            String token = jwtTokenUtil.generateToken(user);
            
            JwtAuthResponse response = new JwtAuthResponse(
                token,
                jwtExpiration,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = jwtTokenUtil.getTokenFromHeader(authHeader);
            
            if (token == null || !jwtTokenUtil.isTokenValid(token)) {
                return ResponseEntity.status(401).body("Invalid token");
            }
            
            String username = jwtTokenUtil.getUsernameFromToken(token);
            Optional<User> userOpt = userRepository.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body("User not found");
            }
            
            User user = userOpt.get();
            
            JwtAuthResponse response = new JwtAuthResponse();
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setRole(user.getRole());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = jwtTokenUtil.getTokenFromHeader(authHeader);
            
            if (token == null) {
                return ResponseEntity.status(400).body("Token missing");
            }
            
            if (jwtTokenUtil.isTokenValid(token)) {
                String username = jwtTokenUtil.getUsernameFromToken(token);
                String role = jwtTokenUtil.getRoleFromToken(token);
                
                return ResponseEntity.ok().body("Token valid for user: " + username + " with role: " + role);
            } else {
                return ResponseEntity.status(401).body("Invalid or expired token");
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }
}