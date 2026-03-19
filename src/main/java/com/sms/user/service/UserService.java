package com.sms.user.service;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.CreateUserRequest;
import com.sms.user.dto.request.UpdateUserRequest;
import com.sms.user.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    ApiResponse<UserResponse> createUser(CreateUserRequest request);
    ApiResponse<UserResponse> getUserById(Long userId);
    ApiResponse<UserResponse> getUserByEmail(String email);
    ApiResponse<List<UserResponse>> getAllUsers(String userType, Boolean isActive, Pageable pageable);
    ApiResponse<UserResponse> updateUser(Long userId, UpdateUserRequest request);
    ApiResponse<Void> deleteUser(Long userId);
    ApiResponse<Void> activateUser(Long userId);
    ApiResponse<Void> deactivateUser(Long userId);
}