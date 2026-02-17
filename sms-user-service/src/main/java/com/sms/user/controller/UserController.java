package com.sms.user.controller;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.CreateUserRequest;
import com.sms.user.dto.request.UpdateUserRequest;
import com.sms.user.dto.response.UserResponse;
import com.sms.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("POST /api/users - Email: {}", request.getEmail());
        ApiResponse<UserResponse> response = userService.createUser(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {
        log.info("GET /api/users/{}", userId);
        ApiResponse<UserResponse> response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(@PathVariable String email) {
        log.info("GET /api/users/email/{}", email);
        ApiResponse<UserResponse> response = userService.getUserByEmail(email);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        log.info("GET /api/users - Type: {}, Active: {}, Page: {}, Size: {}", userType, isActive, page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? 
            Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        ApiResponse<List<UserResponse>> response = userService.getAllUsers(userType, isActive, pageable);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{userId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("PUT /api/users/{}", userId);
        ApiResponse<UserResponse> response = userService.updateUser(userId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        log.info("DELETE /api/users/{}", userId);
        ApiResponse<Void> response = userService.deleteUser(userId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{userId}/activate")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable Long userId) {
        log.info("PUT /api/users/{}/activate", userId);
        ApiResponse<Void> response = userService.activateUser(userId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{userId}/deactivate")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable Long userId) {
        log.info("PUT /api/users/{}/deactivate", userId);
        ApiResponse<Void> response = userService.deactivateUser(userId);
        return ResponseEntity.ok(response);
    }
}