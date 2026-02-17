/* 
package com.fooddelivery.user_service.service;

import com.fooddelivery.user_service.User;
import com.fooddelivery.user_service.UserRepository;
import com.fooddelivery.user_service.dto.AuthResponse;
import com.fooddelivery.user_service.dto.LoginRequest;
import com.fooddelivery.user_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthResponse login(LoginRequest request) {
        // 1) Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        // 2) Compare raw password with hashed password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        // 3) Generate JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        // 4) Return token + user info
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpirationMs())
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
*/


package com.fooddelivery.user_service.service;

import com.fooddelivery.user_service.Role;
import com.fooddelivery.user_service.User;
import com.fooddelivery.user_service.UserRepository;
import com.fooddelivery.user_service.dto.AuthResponse;
import com.fooddelivery.user_service.dto.LoginRequest;
import com.fooddelivery.user_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthResponse login(LoginRequest request) {
        System.out.println(">>> Login attempt for email: " + request.getEmail());
        
        // 1) find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.out.println(">>> User not found");
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
                });

        System.out.println(">>> User found: " + user.getEmail() + ", role: " + user.getRole());
        System.out.println(">>> Checking password...");
        
        // 2) verify password
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        System.out.println(">>> Password matches: " + passwordMatches);
        
        if (!passwordMatches) {
            System.out.println(">>> Password mismatch!");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        System.out.println(">>> Password verified, generating token...");

        // 3) build UserDetails for JWT
        List<SimpleGrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                authorities
        );

        // 4) generate token with userId
        String token = jwtUtil.generateTokenWithUserId(userDetails, user.getId());
        System.out.println(">>> Token generated successfully");

        // 5) return token + user info
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .expiresInMs(jwtUtil.getExpirationMs())
                .build();
    }
}