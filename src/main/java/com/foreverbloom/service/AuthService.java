package com.foreverbloom.service;

import com.foreverbloom.dto.auth.AuthResponse;
import com.foreverbloom.dto.auth.LoginRequest;
import com.foreverbloom.dto.auth.RegisterRequest;
import com.foreverbloom.dto.auth.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);

    UserResponse getCurrentUser();

    void forgotPassword(String email);

    void resetPassword(String token, String newPassword);
}
