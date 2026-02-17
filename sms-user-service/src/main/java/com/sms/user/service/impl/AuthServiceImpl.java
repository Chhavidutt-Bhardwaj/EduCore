package com.sms.user.service.impl;

import com.sms.common.exception.*;
import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.*;
import com.sms.user.dto.response.LoginResponse;
import com.sms.user.dto.response.UserResponse;
import com.sms.user.entity.User;
import com.sms.user.entity.School;
import com.sms.user.enums.UserType;
import com.sms.user.repository.UserRepository;
import com.sms.user.repository.SchoolRepository;
import com.sms.user.security.jwt.JwtTokenProvider;
import com.sms.user.security.TenantContext;
import com.sms.user.service.AuthService;
import com.sms.user.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    
    @Override
    public ApiResponse<LoginResponse> login(LoginRequest request) {
        log.info("==> Login attempt initiated for email: {}", request.getEmail());
        
        try {
            // Find user by email
            User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed - User not found: {}", request.getEmail());
                    return new UnauthorizedException("Invalid email or password");
                });
            
            log.debug(" User found: {} (ID: {})", user.getEmail(), user.getId());
            
            // Check if user is active
            if (!user.getIsActive()) {
                log.warn("Login failed - User account inactive: {}", user.getEmail());
                throw new UnauthorizedException("Account is inactive. Please contact administrator.");
            }
            
            // Check school status
            if (!user.getSchool().getIsActive()) {
                log.warn("Login failed - School account inactive for user: {}", user.getEmail());
                throw new UnauthorizedException("School account is inactive. Please contact support.");
            }
            
            log.debug("Authenticating user: {}", user.getEmail());
            
            // Authenticate
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            
            log.debug("Authentication successful for user: {}", user.getEmail());
            
            // Generate JWT token
            String token = jwtTokenProvider.generateToken(authentication, user.getSchool().getId());
            
            log.debug("JWT token generated for user: {}", user.getEmail());
            
            // Update last login
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            log.debug("Last login updated for user: {}", user.getEmail());
            
            LoginResponse response = LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .userType(user.getUserType().toString())
                .schoolId(user.getSchool().getId())
                .schoolName(user.getSchool().getSchoolName())
                .expiresIn(jwtTokenProvider.getExpirationTime())
                .build();
            
            log.info("<== User logged in successfully: {} (ID: {})", user.getEmail(), user.getId());
            
            return ApiResponse.success("Login successful", response);
            
        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Login failed for user: {} - Error: {}", request.getEmail(), e.getMessage(), e);
            throw new UnauthorizedException("Invalid email or password");
        }
    }
    
    @Override
    public ApiResponse<UserResponse> register(RegisterRequest request) {
        log.info("==> User registration initiated for email: {}", request.getEmail());
        
        Long schoolId = TenantContext.getTenantId();
        log.debug("Tenant context - School ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> {
                log.error("Registration failed - School not found: {}", schoolId);
                return new ResourceNotFoundException("School", schoolId.toString());
            });
        
        log.debug("School found: {} (ID: {})", school.getSchoolName(), school.getId());
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed - Email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Registration failed - Username already exists: {}", request.getUsername());
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        
        log.debug("Creating new user with email: {}", request.getEmail());
        
        // Create user
        User user = User.builder()
            .school(school)
            .username(request.getUsername())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .phone(request.getPhone())
            .userType(UserType.valueOf(request.getUserType()))
            .isActive(true)
            .isEmailVerified(false)
            .build();
        
        // Generate email verification token
        String verificationToken = UUID.randomUUID().toString();
        user.setEmailVerificationToken(verificationToken);
        
        user = userRepository.save(user);
        
        log.info("User created successfully: {} (ID: {})", user.getEmail(), user.getId());
        
        // Send verification email asynchronously
        try {
            log.debug("Sending verification email to: {}", user.getEmail());
            emailService.sendVerificationEmail(user.getEmail(), verificationToken);
            log.debug("Verification email sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to: {} - Error: {}", user.getEmail(), e.getMessage(), e);
        }
        
        UserResponse response = mapToUserResponse(user);
        
        log.info("<== User registered successfully: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("Registration successful. Please verify your email.", response);
    }
    
    @Override
    public ApiResponse<Void> verifyEmail(String token) {
        log.info("==> Email verification initiated with token: {}", token.substring(0, 8) + "...");
        
        User user = userRepository.findByEmailVerificationToken(token)
            .orElseThrow(() -> {
                log.warn("Email verification failed - Invalid token: {}", token.substring(0, 8) + "...");
                return new InvalidRequestException("Invalid or expired verification token");
            });
        
        log.debug("User found for verification: {} (ID: {})", user.getEmail(), user.getId());
        
        user.setIsEmailVerified(true);
        user.setEmailVerificationToken(null);
        userRepository.save(user);
        
        log.info("<== Email verified successfully for user: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("Email verified successfully");
    }
    
    @Override
    public ApiResponse<Void> forgotPassword(String email) {
        log.info("==> Forgot password initiated for email: {}", email);
        
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> {
                log.warn("Forgot password failed - User not found: {}", email);
                return new ResourceNotFoundException("User with email", email);
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        // Generate password reset token
        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetExpiry(LocalDateTime.now().plusHours(24));
        userRepository.save(user);
        
        log.debug("Password reset token generated for user: {}", user.getEmail());
        
        // Send password reset email
        try {
            log.debug("Sending password reset email to: {}", user.getEmail());
            emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
            log.debug("Password reset email sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {} - Error: {}", user.getEmail(), e.getMessage(), e);
            throw new InvalidRequestException("Failed to send password reset email");
        }
        
        log.info("<== Password reset email sent successfully to: {}", user.getEmail());
        
        return ApiResponse.success("Password reset email sent successfully");
    }
    
    @Override
    public ApiResponse<Void> resetPassword(ResetPasswordRequest request) {
        log.info("==> Password reset initiated with token: {}", request.getToken().substring(0, 8) + "...");
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            log.warn("Password reset failed - Passwords do not match");
            throw new InvalidRequestException("Passwords do not match");
        }
        
        User user = userRepository.findByPasswordResetToken(request.getToken())
            .orElseThrow(() -> {
                log.warn("Password reset failed - Invalid token: {}", request.getToken().substring(0, 8) + "...");
                return new InvalidRequestException("Invalid or expired reset token");
            });
        
        log.debug("User found for password reset: {} (ID: {})", user.getEmail(), user.getId());
        
        // Check if token is expired
        if (user.getPasswordResetExpiry().isBefore(LocalDateTime.now())) {
            log.warn("Password reset failed - Token expired for user: {}", user.getEmail());
            throw new InvalidRequestException("Reset token has expired");
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        userRepository.save(user);
        
        log.info("<== Password reset successfully for user: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("Password reset successful");
    }
    
    @Override
    public ApiResponse<Void> changePassword(Long userId, ChangePasswordRequest request) {
        log.info("==> Password change initiated for user ID: {}", userId);
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            log.warn("Password change failed - Passwords do not match for user ID: {}", userId);
            throw new InvalidRequestException("Passwords do not match");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("Password change failed - User not found: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        // Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            log.warn("Password change failed - Current password incorrect for user: {}", user.getEmail());
            throw new InvalidRequestException("Current password is incorrect");
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        log.info("<== Password changed successfully for user: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("Password changed successfully");
    }
    
    @Override
    public ApiResponse<LoginResponse> refreshToken(String oldToken) {
        log.info("==> Token refresh initiated");
        
        if (!jwtTokenProvider.validateToken(oldToken)) {
            log.warn("Token refresh failed - Invalid token");
            throw new UnauthorizedException("Invalid token");
        }
        
        Long userId = jwtTokenProvider.getUserIdFromToken(oldToken);
        Long schoolId = jwtTokenProvider.getSchoolIdFromToken(oldToken);
        
        log.debug("Token validated - User ID: {}, School ID: {}", userId, schoolId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("Token refresh failed - User not found: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        // Generate new token
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            user.getEmail(), null, user.getAuthorities()
        );
        String newToken = jwtTokenProvider.generateToken(authentication, schoolId);
        
        log.debug("New JWT token generated for user: {}", user.getEmail());
        
        LoginResponse response = LoginResponse.builder()
            .token(newToken)
            .tokenType("Bearer")
            .userId(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .userType(user.getUserType().toString())
            .schoolId(user.getSchool().getId())
            .schoolName(user.getSchool().getSchoolName())
            .expiresIn(jwtTokenProvider.getExpirationTime())
            .build();
        
        log.info("<== Token refreshed successfully for user: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("Token refreshed successfully", response);
    }
    
    @Override
    public ApiResponse<Void> logout(String token) {
        log.info("==> Logout initiated");
        
        try {
            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            log.debug("User ID from token: {}", userId);
            
            // In a production system, you would:
            // 1. Add token to blacklist/redis cache
            // 2. Clear any server-side sessions
            
            log.info("<== User logged out successfully (User ID: {})", userId);
            
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage(), e);
        }
        
        return ApiResponse.success("Logout successful");
    }
    
    private UserResponse mapToUserResponse(User user) {
        log.trace("Mapping user to response: {}", user.getEmail());
        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .phone(user.getPhone())
            .userType(user.getUserType().toString())
            .isActive(user.getIsActive())
            .isEmailVerified(user.getIsEmailVerified())
            .schoolId(user.getSchool().getId())
            .schoolName(user.getSchool().getSchoolName())
            .createdAt(user.getCreatedAt())
            .build();
    }
}