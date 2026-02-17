package com.fooddelivery.user_service.service;

import com.fooddelivery.user_service.Role;
import com.fooddelivery.user_service.User;
import com.fooddelivery.user_service.UserRepository;
import com.fooddelivery.user_service.dto.RegisterRequest;
import com.fooddelivery.user_service.dto.UserResponse;
import com.fooddelivery.user_service.dto.LoginRequest;
import com.fooddelivery.user_service.dto.AuthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        var role = req.getRole() != null ? req.getRole() : Role.CUSTOMER;
        var hashed = passwordEncoder.encode(req.getPassword());
        var user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(hashed)
                .role(role)
                .build();
        var saved = userRepository.save(user);
        return UserResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .role(saved.getRole())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest req) {
        var user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        boolean ok = passwordEncoder.matches(req.getPassword(), user.getPassword());
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        // For now we just return user info. In Step 5 we’ll return a real JWT token.
        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .message("Login successful")
                .build();
    }
}