package com.microservices.user.controller;
import com.microservices.user.model.UserProfile;
import com.microservices.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping
    public ResponseEntity<List<UserProfile>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> getByUserId(@PathVariable Long userId) {
        return userService.getByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public ResponseEntity<UserProfile> create(@RequestBody UserProfile profile) {
        return ResponseEntity.ok(userService.create(profile));
    }
    @PutMapping("/{userId}")
    public ResponseEntity<UserProfile> update(@PathVariable Long userId,
                                               @RequestBody UserProfile profile) {
        return userService.update(userId, profile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "user-service"));
    }
}
