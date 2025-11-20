package com.example.booking.service;

import com.example.booking.entity.User;
import com.example.booking.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@Transactional
public class UserService {

    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder;

    public UserService(UserRepository repo, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    // Register normal user
    public User register(String username, String rawPassword, String fullName) {

        User user = User.builder()
                .username(username)                  // email
                .password(encoder.encode(rawPassword))
                .fullName(fullName)
                .roles(Set.of("ROLE_USER"))
                .build();

        return repo.save(user);
    }

    public User findByUsername(String username) {
        return repo.findByUsername(username).orElse(null);
    }

    public User findById(Long id) {
        return repo.findById(id).orElse(null);
    }
}
