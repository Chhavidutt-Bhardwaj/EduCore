package com.sms.user.controller;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.LoginRequest;
import com.sms.user.dto.request.SchoolOnboardingRequest;
import com.sms.user.service.AuthService;
import com.sms.user.service.SchoolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    private final SchoolService schoolService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest request) {
        ApiResponse<?> response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/school/onboard")
    public ResponseEntity<ApiResponse<?>> onboardSchool(
            @Valid @RequestBody SchoolOnboardingRequest request) {
        ApiResponse<?> response = schoolService.onboardSchool(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<?>> refreshToken(@RequestHeader("Authorization") String token) {
        ApiResponse<?> response = authService.refreshToken(token);
        return ResponseEntity.ok(response);
    }
}