package com.sms.student.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateAdmissionApplicationRequest {
    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    @NotNull(message = "Grade ID is required")
    private Long gradeId;

    // Student Details
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required")
    private String gender;

    private String email;
    private String phone;
    private String nationality;
    private String religion;
    private String category;
    private String bloodGroup;

    // Guardian Details
    private String fatherName;
    private String fatherPhone;
    private String fatherEmail;
    private String fatherOccupation;
    private String motherName;
    private String motherPhone;
    private String motherEmail;
    private String motherOccupation;

    // Address
    @NotBlank(message = "Current address is required")
    private String currentAddress;

    private String permanentAddress;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Postal code is required")
    private String postalCode;

    // Previous Education
    private String previousSchool;
    private String previousClass;
}
