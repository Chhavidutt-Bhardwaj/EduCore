package com.sms.user.service;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.ChangePasswordRequest;
import com.sms.user.dto.request.LoginRequest;
import com.sms.user.dto.request.RegisterRequest;
import com.sms.user.dto.request.ResetPasswordRequest;

public interface AuthService {
    ApiResponse<?> login(LoginRequest request);
    ApiResponse<?> register(RegisterRequest request);
    ApiResponse<Void> verifyEmail(String token);
    ApiResponse<Void> forgotPassword(String email);
    ApiResponse<Void> resetPassword(ResetPasswordRequest request);
    ApiResponse<Void> changePassword(Long userId, ChangePasswordRequest request);
    ApiResponse<?> refreshToken(String token);
    ApiResponse<Void> logout(String token);
}