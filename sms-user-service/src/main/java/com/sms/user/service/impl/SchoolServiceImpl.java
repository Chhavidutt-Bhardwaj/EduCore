package com.sms.user.service.impl;

import com.sms.common.exception.*;
import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.SchoolOnboardingRequest;
import com.sms.user.dto.request.UpdateSchoolRequest;
import com.sms.user.dto.response.SchoolResponse;
import com.sms.user.entity.School;
import com.sms.user.enums.SubscriptionPlan;
import com.sms.user.enums.SubscriptionStatus;
import com.sms.user.entity.User;
import com.sms.user.enums.UserType;
import com.sms.user.repository.SchoolRepository;
import com.sms.user.repository.UserRepository;
import com.sms.user.service.EmailService;
import com.sms.user.service.SchoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SchoolServiceImpl implements SchoolService {
    
    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    @Override
    public ApiResponse<SchoolResponse> onboardSchool(SchoolOnboardingRequest request) {
        log.info("==> School onboarding initiated for: {}", request.getSchoolName());
        log.debug("Onboarding details - Subdomain: {}, Code: {}, Email: {}", 
            request.getSubdomain(), request.getSchoolCode(), request.getSchoolEmail());
        
        // Validate subdomain uniqueness
        if (schoolRepository.existsBySubdomain(request.getSubdomain())) {
            log.warn("Onboarding failed - Subdomain already exists: {}", request.getSubdomain());
            throw new DuplicateResourceException("School", "subdomain", request.getSubdomain());
        }
        
        // Validate school code uniqueness
        if (schoolRepository.existsBySchoolCode(request.getSchoolCode())) {
            log.warn("Onboarding failed - School code already exists: {}", request.getSchoolCode());
            throw new DuplicateResourceException("School", "school code", request.getSchoolCode());
        }
        
        // Validate admin email uniqueness
        if (userRepository.existsByEmail(request.getAdminEmail())) {
            log.warn("Onboarding failed - Admin email already exists: {}", request.getAdminEmail());
            throw new DuplicateResourceException("User", "email", request.getAdminEmail());
        }
        
        log.debug("Validation passed for school: {}", request.getSchoolName());
        
        // Determine subscription plan and trial period
        SubscriptionPlan plan = request.getSubscriptionPlan() != null ?
            SubscriptionPlan.valueOf(request.getSubscriptionPlan()) : SubscriptionPlan.BASIC;
        
        LocalDateTime trialEndDate = LocalDateTime.now().plusDays(30);
        
        log.debug("Subscription plan: {}, Trial end date: {}", plan, trialEndDate);
        
        // Create school
        School school = School.builder()
            .subdomain(request.getSubdomain())
            .schoolName(request.getSchoolName())
            .schoolCode(request.getSchoolCode())
            .email(request.getSchoolEmail())
            .phone(request.getSchoolPhone())
            .address(request.getAddress())
            .city(request.getCity())
            .state(request.getState())
            .country(request.getCountry())
            .postalCode(request.getPostalCode())
            .subscriptionPlan(plan)
            .subscriptionStatus(SubscriptionStatus.TRIAL)
            .trialEndDate(trialEndDate)
            .subscriptionStartDate(LocalDateTime.now())
            .maxStudents(getMaxStudentsForPlan(plan))
            .website(request.getWebsite())
            .isActive(true)
            .build();
        
        school = schoolRepository.save(school);
        
        log.info("School created successfully: {} (ID: {})", school.getSchoolName(), school.getId());
        
        // Create school admin user
        String tempPassword = generateTemporaryPassword();
        
        log.debug("Creating admin user for email: {}", request.getAdminEmail());
        
        User admin = User.builder()
            .school(school)
            .username(request.getAdminEmail().split("@")[0])
            .email(request.getAdminEmail())
            .passwordHash(passwordEncoder.encode(tempPassword))
            .firstName(request.getAdminFirstName())
            .lastName(request.getAdminLastName())
            .phone(request.getAdminPhone())
            .userType(UserType.SCHOOL_ADMIN)
            .isActive(true)
            .isEmailVerified(false)
            .build();
        
        admin = userRepository.save(admin);
        
        log.info("Admin user created successfully: {} (ID: {})", admin.getEmail(), admin.getId());
        
        // Send welcome email with credentials
        try {
            log.debug("Sending onboarding email to: {}", request.getAdminEmail());
            emailService.sendSchoolOnboardingEmail(
                request.getAdminEmail(),
                request.getSchoolName(),
                request.getSubdomain(),
                request.getAdminEmail(),
                tempPassword
            );
            log.debug("Onboarding email sent successfully");
        } catch (Exception e) {
            log.error("Failed to send onboarding email to: {} - Error: {}", 
                request.getAdminEmail(), e.getMessage(), e);
        }
        
        SchoolResponse response = mapToSchoolResponse(school);
        
        log.info("<== School onboarded successfully: {} (ID: {})", school.getSchoolName(), school.getId());
        
        return ApiResponse.success("School onboarded successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SchoolResponse> getSchoolById(Long schoolId) {
        log.info("==> Fetching school by ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> {
                log.error("School not found with ID: {}", schoolId);
                return new ResourceNotFoundException("School", schoolId.toString());
            });
        
        log.debug("School found: {} (ID: {})", school.getSchoolName(), school.getId());
        
        SchoolResponse response = mapToSchoolResponse(school);
        
        log.info("<== School retrieved successfully: {}", school.getSchoolName());
        
        return ApiResponse.success("School retrieved successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SchoolResponse> getSchoolBySubdomain(String subdomain) {
        log.info("==> Fetching school by subdomain: {}", subdomain);
        
        School school = schoolRepository.findBySubdomain(subdomain)
            .orElseThrow(() -> {
                log.error("School not found with subdomain: {}", subdomain);
                return new ResourceNotFoundException("School with subdomain", subdomain);
            });
        
        log.debug("School found: {} (ID: {})", school.getSchoolName(), school.getId());
        
        SchoolResponse response = mapToSchoolResponse(school);
        
        log.info("<== School retrieved successfully: {}", school.getSchoolName());
        
        return ApiResponse.success("School retrieved successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SchoolResponse>> getAllSchools() {
        log.info("==> Fetching all schools");
        
        List<School> schools = schoolRepository.findAll();
        
        log.debug("Found {} schools", schools.size());
        
        List<SchoolResponse> responses = schools.stream()
            .map(this::mapToSchoolResponse)
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} schools successfully", responses.size());
        
        return ApiResponse.success("Schools retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<SchoolResponse> updateSchool(Long schoolId, UpdateSchoolRequest request) {
        log.info("==> Updating school with ID: {}", schoolId);
        log.debug("Update request details: {}", request);
        
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> {
                log.error("School not found with ID: {}", schoolId);
                return new ResourceNotFoundException("School", schoolId.toString());
            });
        
        log.debug("School found: {} (ID: {})", school.getSchoolName(), school.getId());
        
        // Update fields
        boolean updated = false;
        
        if (request.getSchoolName() != null && !request.getSchoolName().equals(school.getSchoolName())) {
            log.debug("Updating school name from '{}' to '{}'", school.getSchoolName(), request.getSchoolName());
            school.setSchoolName(request.getSchoolName());
            updated = true;
        }
        if (request.getEmail() != null && !request.getEmail().equals(school.getEmail())) {
            log.debug("Updating email from '{}' to '{}'", school.getEmail(), request.getEmail());
            school.setEmail(request.getEmail());
            updated = true;
        }
        if (request.getPhone() != null && !request.getPhone().equals(school.getPhone())) {
            log.debug("Updating phone");
            school.setPhone(request.getPhone());
            updated = true;
        }
        if (request.getAddress() != null) {
            school.setAddress(request.getAddress());
            updated = true;
        }
        if (request.getCity() != null) {
            school.setCity(request.getCity());
            updated = true;
        }
        if (request.getState() != null) {
            school.setState(request.getState());
            updated = true;
        }
        if (request.getCountry() != null) {
            school.setCountry(request.getCountry());
            updated = true;
        }
        if (request.getPostalCode() != null) {
            school.setPostalCode(request.getPostalCode());
            updated = true;
        }
        if (request.getWebsite() != null) {
            school.setWebsite(request.getWebsite());
            updated = true;
        }
        if (request.getLogoUrl() != null) {
            school.setLogoUrl(request.getLogoUrl());
            updated = true;
        }
        
        if (updated) {
            school = schoolRepository.save(school);
            log.info("School updated successfully: {} (ID: {})", school.getSchoolName(), school.getId());
        } else {
            log.debug("No changes detected for school: {}", school.getId());
        }
        
        SchoolResponse response = mapToSchoolResponse(school);
        
        log.info("<== School update completed for ID: {}", schoolId);
        
        return ApiResponse.success("School updated successfully", response);
    }
    
    @Override
    public ApiResponse<Void> updateSubscription(Long schoolId, String plan, String status) {
        log.info("==> Updating subscription for school ID: {}", schoolId);
        log.debug("New plan: {}, New status: {}", plan, status);
        
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> {
                log.error("School not found with ID: {}", schoolId);
                return new ResourceNotFoundException("School", schoolId.toString());
            });
        
        log.debug("School found: {} (ID: {})", school.getSchoolName(), school.getId());
        
        boolean updated = false;
        
        if (plan != null) {
            SubscriptionPlan newPlan = SubscriptionPlan.valueOf(plan);
            log.debug("Updating subscription plan from '{}' to '{}'", school.getSubscriptionPlan(), newPlan);
            school.setSubscriptionPlan(newPlan);
            school.setMaxStudents(getMaxStudentsForPlan(newPlan));
            updated = true;
        }
        
        if (status != null) {
            SubscriptionStatus newStatus = SubscriptionStatus.valueOf(status);
            log.debug("Updating subscription status from '{}' to '{}'", school.getSubscriptionStatus(), newStatus);
            school.setSubscriptionStatus(newStatus);
            
            if (newStatus == SubscriptionStatus.ACTIVE) {
                school.setSubscriptionStartDate(LocalDateTime.now());
                school.setSubscriptionEndDate(LocalDateTime.now().plusYears(1));
                log.debug("Set subscription dates - Start: {}, End: {}", 
                    school.getSubscriptionStartDate(), school.getSubscriptionEndDate());
            } else if (newStatus == SubscriptionStatus.EXPIRED || 
                       newStatus == SubscriptionStatus.SUSPENDED) {
                school.setIsActive(false);
                log.debug("School marked as inactive due to subscription status: {}", newStatus);
            }
            updated = true;
        }
        
        if (updated) {
            schoolRepository.save(school);
            log.info("Subscription updated successfully for school: {} (ID: {})", school.getSchoolName(), school.getId());
        }
        
        log.info("<== Subscription update completed for school ID: {}", schoolId);
        
        return ApiResponse.success("Subscription updated successfully");
    }
    
    @Override
    public ApiResponse<Void> deleteSchool(Long schoolId) {
        log.info("==> Deleting school with ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> {
                log.error("School not found with ID: {}", schoolId);
                return new ResourceNotFoundException("School", schoolId.toString());
            });
        
        log.debug("School found: {} (ID: {})", school.getSchoolName(), school.getId());
        
        // Soft delete
        school.setIsActive(false);
        school.setSubscriptionStatus(SubscriptionStatus.CANCELLED);
        schoolRepository.save(school);
        
        log.info("<== School deactivated successfully: {} (ID: {})", school.getSchoolName(), school.getId());
        
        return ApiResponse.success("School deleted successfully");
    }
    
    private String generateTemporaryPassword() {
        String password = UUID.randomUUID().toString().substring(0, 10);
        log.trace("Generated temporary password");
        return password;
    }
    
    private Integer getMaxStudentsForPlan(SubscriptionPlan plan) {
        Integer maxStudents = switch (plan) {
            case BASIC -> 500;
            case PROFESSIONAL -> 2000;
            case ENTERPRISE -> 10000;
            case CUSTOM -> 999999;
        };
        log.trace("Max students for plan {}: {}", plan, maxStudents);
        return maxStudents;
    }
    
    private SchoolResponse mapToSchoolResponse(School school) {
        log.trace("Mapping school to response: {}", school.getSchoolName());
        return SchoolResponse.builder()
            .id(school.getId())
            .subdomain(school.getSubdomain())
            .schoolName(school.getSchoolName())
            .schoolCode(school.getSchoolCode())
            .email(school.getEmail())
            .phone(school.getPhone())
            .address(school.getAddress())
            .city(school.getCity())
            .state(school.getState())
            .country(school.getCountry())
            .postalCode(school.getPostalCode())
            .subscriptionPlan(school.getSubscriptionPlan().toString())
            .subscriptionStatus(school.getSubscriptionStatus().toString())
            .trialEndDate(school.getTrialEndDate())
            .subscriptionStartDate(school.getSubscriptionStartDate())
            .subscriptionEndDate(school.getSubscriptionEndDate())
            .maxStudents(school.getMaxStudents())
            .logoUrl(school.getLogoUrl())
            .website(school.getWebsite())
            .isActive(school.getIsActive())
            .createdAt(school.getCreatedAt())
            .build();
    }
}