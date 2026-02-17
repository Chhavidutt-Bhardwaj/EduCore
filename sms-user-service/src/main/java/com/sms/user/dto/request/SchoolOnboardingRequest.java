package com.sms.user.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SchoolOnboardingRequest {
    
    // School Information
    @NotBlank(message = "Subdomain is required")
    @Pattern(regexp = "^[a-z0-9-]+$", message = "Subdomain must contain only lowercase letters, numbers, and hyphens")
    @Size(min = 3, max = 50, message = "Subdomain must be between 3 and 50 characters")
    private String subdomain;
    
    @NotBlank(message = "School name is required")
    private String schoolName;
    
    @NotBlank(message = "School code is required")
    private String schoolCode;
    
    @NotBlank(message = "School email is required")
    @Email(message = "Invalid email format")
    private String schoolEmail;
    
    private String schoolPhone;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String website;
    private String subscriptionPlan; // BASIC, PROFESSIONAL, ENTERPRISE, CUSTOM
    
    // Admin Information
    @NotBlank(message = "Admin first name is required")
    private String adminFirstName;
    
    @NotBlank(message = "Admin last name is required")
    private String adminLastName;
    
    @NotBlank(message = "Admin email is required")
    @Email(message = "Invalid email format")
    private String adminEmail;
    
    private String adminPhone;
}