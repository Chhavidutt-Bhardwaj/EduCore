package com.sms.student.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GuardianRequest {
    @NotBlank(message = "Guardian type is required")
    private String guardianType; // FATHER, MOTHER, LEGAL_GUARDIAN

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Phone is required")
    private String phone;

    private String occupation;
    private String organization;
    private String designation;
    private Double annualIncome;
    private String qualification;
    private String officeAddress;
    private String officePhone;

    private String relationship; // FATHER, MOTHER, GUARDIAN
    private Boolean isPrimary;
    private Boolean canPickup;
    private Boolean canAuthorize;
}
