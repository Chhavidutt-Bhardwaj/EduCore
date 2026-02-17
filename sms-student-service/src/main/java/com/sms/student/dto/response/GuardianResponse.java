package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuardianResponse {
    private Long id;
    private Long userId;
    private String guardianType;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String relationship;
    private String occupation;
    private String organization;
    private String designation;
    private Double annualIncome;
    private Boolean isPrimary;
    private Boolean canPickup;
    private Boolean canAuthorize;
}
