package com.sms.user.service.impl;

import com.sms.common.exception.*;
import com.sms.common.response.ApiResponse;
import com.sms.common.response.Meta;
import com.sms.user.dto.request.CreateUserRequest;
import com.sms.user.dto.request.UpdateUserRequest;
import com.sms.user.dto.response.UserResponse;
import com.sms.user.entity.School;
import com.sms.user.entity.User;
import com.sms.user.enums.Gender;
import com.sms.user.enums.UserType;
import com.sms.user.repository.SchoolRepository;
import com.sms.user.repository.UserRepository;
import com.sms.user.security.TenantContext;
import com.sms.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public ApiResponse<UserResponse> createUser(CreateUserRequest request) {
        log.info("==> Creating user with email: {}", request.getEmail());
        
        Long schoolId = TenantContext.getTenantId();
        log.debug("Tenant context - School ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> {
                log.error("School not found with ID: {}", schoolId);
                return new ResourceNotFoundException("School", schoolId.toString());
            });
        
        // Validate email uniqueness
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("User creation failed - Email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        
        // Validate username uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("User creation failed - Username already exists: {}", request.getUsername());
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        
        log.debug("Validation passed for user: {}", request.getEmail());
        
        // Generate temporary password if not provided
        String password = request.getPassword() != null ? 
            request.getPassword() : generateTemporaryPassword();
        
        User user = User.builder()
            .school(school)
            .username(request.getUsername())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(password))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .phone(request.getPhone())
            .dateOfBirth(request.getDateOfBirth())
            .gender(request.getGender() != null ? 
                Gender.valueOf(request.getGender()) : null)
            .userType(UserType.valueOf(request.getUserType()))
            .isActive(true)
            .isEmailVerified(false)
            .build();
        
        user = userRepository.save(user);
        
        log.info("<== User created successfully: {} (ID: {})", user.getEmail(), user.getId());
        
        UserResponse response = mapToUserResponse(user);
        
        return ApiResponse.success("User created successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<UserResponse> getUserById(Long userId) {
        log.info("==> Fetching user by ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("User not found with ID: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        UserResponse response = mapToUserResponse(user);
        
        log.info("<== User retrieved successfully: {}", user.getEmail());
        
        return ApiResponse.success("User retrieved successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<UserResponse> getUserByEmail(String email) {
        log.info("==> Fetching user by email: {}", email);
        
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> {
                log.error("User not found with email: {}", email);
                return new ResourceNotFoundException("User with email", email);
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        UserResponse response = mapToUserResponse(user);
        
        log.info("<== User retrieved successfully: {}", user.getEmail());
        
        return ApiResponse.success("User retrieved successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<UserResponse>> getAllUsers(String userType, Boolean isActive, Pageable pageable) {
        log.info("==> Fetching users - Type: {}, Active: {}, Page: {}", userType, isActive, pageable.getPageNumber());
        
        Long schoolId = TenantContext.getTenantId();
        log.debug("Tenant context - School ID: {}", schoolId);
        
        Page<User> userPage;
        
        if (userType != null && isActive != null) {
            userPage = userRepository.findBySchoolIdAndUserTypeAndIsActive(
                schoolId, UserType.valueOf(userType), isActive, pageable);
        } else if (userType != null) {
            userPage = userRepository.findBySchoolIdAndUserType(
                schoolId, UserType.valueOf(userType), pageable);
        } else if (isActive != null) {
            userPage = userRepository.findBySchoolIdAndIsActive(schoolId, isActive, pageable);
        } else {
            userPage = userRepository.findBySchoolId(schoolId, pageable);
        }
        
        log.debug("Found {} users out of {} total", userPage.getNumberOfElements(), userPage.getTotalElements());
        
        List<UserResponse> responses = userPage.getContent().stream()
            .map(this::mapToUserResponse)
            .collect(Collectors.toList());
        
        Meta meta = Meta.of(
            userPage.getNumber(),
            userPage.getSize(),
            userPage.getTotalElements(),
            userPage.getTotalPages()
        );
        
        log.info("<== Retrieved {} users successfully", responses.size());
        
        return ApiResponse.success("Users retrieved successfully", responses, meta);
    }
    
    @Override
    public ApiResponse<UserResponse> updateUser(Long userId, UpdateUserRequest request) {
        log.info("==> Updating user with ID: {}", userId);
        log.debug("Update request details: {}", request);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("User not found with ID: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        boolean updated = false;
        
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
            updated = true;
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
            updated = true;
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
            updated = true;
        }
        if (request.getDateOfBirth() != null) {
            user.setDateOfBirth(request.getDateOfBirth());
            updated = true;
        }
        if (request.getProfilePictureUrl() != null) {
            user.setProfilePictureUrl(request.getProfilePictureUrl());
            updated = true;
        }
        
        if (updated) {
            user = userRepository.save(user);
            log.info("User updated successfully: {} (ID: {})", user.getEmail(), user.getId());
        } else {
            log.debug("No changes detected for user: {}", user.getId());
        }
        
        UserResponse response = mapToUserResponse(user);
        
        log.info("<== User update completed for ID: {}", userId);
        
        return ApiResponse.success("User updated successfully", response);
    }
    
    @Override
    public ApiResponse<Void> deleteUser(Long userId) {
        log.info("==> Deleting user with ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("User not found with ID: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        log.debug("User found: {} (ID: {})", user.getEmail(), user.getId());
        
        // Soft delete
        user.setIsActive(false);
        userRepository.save(user);
        
        log.info("<== User deactivated successfully: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("User deleted successfully");
    }
    
    @Override
    public ApiResponse<Void> activateUser(Long userId) {
        log.info("==> Activating user with ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("User not found with ID: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        user.setIsActive(true);
        userRepository.save(user);
        
        log.info("<== User activated successfully: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("User activated successfully");
    }
    
    @Override
    public ApiResponse<Void> deactivateUser(Long userId) {
        log.info("==> Deactivating user with ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.error("User not found with ID: {}", userId);
                return new ResourceNotFoundException("User", userId.toString());
            });
        
        user.setIsActive(false);
        userRepository.save(user);
        
        log.info("<== User deactivated successfully: {} (ID: {})", user.getEmail(), user.getId());
        
        return ApiResponse.success("User deactivated successfully");
    }
    
    private String generateTemporaryPassword() {
        String password = UUID.randomUUID().toString().substring(0, 10);
        log.trace("Generated temporary password");
        return password;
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