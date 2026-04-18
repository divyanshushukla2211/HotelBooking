package com.example.Hotelbooking.Service;

import com.example.Hotelbooking.Models.User;
import com.example.Hotelbooking.Repository.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user) {
        userRepository.findByEmail(user.getEmail()).ifPresent(existing -> {
            throw new IllegalArgumentException("Email already registered: " + user.getEmail());
        });
        user.setRole(user.getRole() == null ? "USER" : user.getRole());
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> user.getPassword() != null && user.getPassword().equals(password));
    }
}
