package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
    private String fullName;
    private LocalDate dateOfBirth;
    private Integer age;
    private String gender;
    private String bloodGroup;
    private String phoneNumber;
    private String email;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String nationality;
    private String religion;
    private String category;
    private LocalDate admissionDate;
    private String profilePictureUrl;
    private String status;
    private String remarks;
    
    // Current enrollment info
    private String currentGrade;
    private String currentSection;
    private String currentAcademicYear;

    // temporary username and password
    private String password;
    private String username;

    // school Info
    private String schoolName;

    private LocalDateTime createdAt;
}