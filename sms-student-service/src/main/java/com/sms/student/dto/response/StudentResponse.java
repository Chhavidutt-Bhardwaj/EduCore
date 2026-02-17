package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    private Long id;
    private Long userId;
    private String admissionNumber;
    private String rollNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private LocalDate dateOfBirth;
    private Integer age;
    private String placeOfBirth;
    private String nationality;
    private String religion;
    private String caste;
    private String category;
    private String bloodGroup;
    private String currentStatus;
    private String studentPhotoUrl;
    private LocalDate admissionDate;
    
    // Current Enrollment
    private EnrollmentInfo currentEnrollment;
    
    // Guardians
    private List<GuardianResponse> guardians;
    
    // Addresses
    private List<AddressResponse> addresses;
    
    // Emergency Contact
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelation;
    
    // Medical
    private String medicalConditions;
    private String allergies;
    
    // Transport & Hostel
    private Boolean isTransportRequired;
    private Boolean isHostelRequired;
}

