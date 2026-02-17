package com.fooddelivery.user_service.service;

import com.fooddelivery.user_service.dto.RegisterRequest;
import com.fooddelivery.user_service.dto.UserResponse;
import com.fooddelivery.user_service.dto.LoginRequest;
import com.fooddelivery.user_service.dto.AuthResponse;

public interface UserService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}