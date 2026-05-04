package com.microservices.user.service;
import com.microservices.user.model.UserProfile;
import com.microservices.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserProfileRepository repo;
    public UserService(UserProfileRepository repo) { this.repo = repo; }

    public List<UserProfile> getAll() { return repo.findAll(); }
    public Optional<UserProfile> getByUserId(Long userId) { return repo.findByUserId(userId); }
    public UserProfile create(UserProfile p) { return repo.save(p); }
    public Optional<UserProfile> update(Long userId, UserProfile updated) {
        return repo.findByUserId(userId).map(p -> {
            p.setFullName(updated.getFullName());
            p.setPhone(updated.getPhone());
            p.setAddress(updated.getAddress());
            p.setEmail(updated.getEmail());
            return repo.save(p);
        });
    }
}
