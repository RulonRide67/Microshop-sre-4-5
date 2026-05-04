package com.microservices.auth.service;

import com.microservices.auth.model.User;
import com.microservices.auth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Map<String, Object> register(String username, String email, String password) {
        Map<String, Object> response = new HashMap<>();
        if (username == null || email == null || password == null) {
            response.put("error", "All fields are required");
            return response;
        }
        if (userRepository.existsByUsername(username)) {
            response.put("error", "Username already exists");
            return response;
        }
        if (userRepository.existsByEmail(email)) {
            response.put("error", "Email already registered");
            return response;
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        // NOTE: In production, use BCryptPasswordEncoder
        user.setPassword(password);
        userRepository.save(user);

        response.put("success", true);
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        response.put("message", "User registered successfully");
        return response;
    }

    public Map<String, Object> login(String username, String password) {
        Map<String, Object> response = new HashMap<>();
        if (username == null || password == null) {
            response.put("error", "Username and password are required");
            return response;
        }
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(password)) {
            response.put("error", "Invalid credentials");
            return response;
        }
        User user = userOpt.get();
        // Simplified token — in production use JWT
        String token = "token-" + user.getId() + "-" + System.currentTimeMillis();
        response.put("success", true);
        response.put("token", token);
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        return response;
    }

    public Map<String, Object> validate(String authHeader) {
        Map<String, Object> response = new HashMap<>();
        if (authHeader != null && authHeader.startsWith("Bearer token-")) {
            response.put("valid", true);
            response.put("message", "Token is valid");
        } else {
            response.put("valid", false);
            response.put("message", "Invalid or missing token");
        }
        return response;
    }
}
