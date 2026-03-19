package com.sms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateStudentRequest {
    
    // User Details
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    @Email(message = "Valid email is required")
    private String email;
    
    private String phone;
    
    @NotBlank(message = "Gender is required")
    private String gender;
    
    // Student Specific
    @NotBlank(message = "Admission number is required")
    private String admissionNumber;
    
    @NotNull(message = "Admission date is required")
    private LocalDate admissionDate;
    
    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;
    
    private String placeOfBirth;
    private String nationality;
    private String religion;
    private String caste;
    private String category;
    private String bloodGroup;
    private String aadhaarNumber;
    private String previousSchool;
    private String previousClass;
    private String medicalConditions;
    private String allergies;
    
    // Emergency Contact
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelation;
    
    // Preferences
    private Boolean isTransportRequired;
    private Boolean isHostelRequired;
    
    // Address
    private List<AddressRequest> addresses;
    
    // Guardians
    private List<GuardianRequest> guardians;
}

