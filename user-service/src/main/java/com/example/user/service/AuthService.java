package com.example.user.service;

import com.example.user.dto.AuthResponse;
import com.example.user.model.User;
import com.example.user.repository.UserRepository;
import com.example.user.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            if (user.getUsername().toLowerCase().contains("admin")) {
                user.setRole("ADMIN");
            } else {
                user.setRole("USER");
            }
        }
        return userRepository.save(user);
    }

    public AuthResponse login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (passwordEncoder.matches(password, user.getPassword())) {
            String token = jwtUtils.generateToken(username, user.getRole());
            return new AuthResponse(token, user.getId(), user.getUsername(), user.getRole());
        } else {
            throw new RuntimeException("Invalid credentials");
        }
    }
}
