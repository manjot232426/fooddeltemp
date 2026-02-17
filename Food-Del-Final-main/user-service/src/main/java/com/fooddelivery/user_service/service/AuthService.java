package com.fooddelivery.user_service.service;

import com.fooddelivery.user_service.dto.AuthResponse;
import com.fooddelivery.user_service.dto.LoginRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
}
