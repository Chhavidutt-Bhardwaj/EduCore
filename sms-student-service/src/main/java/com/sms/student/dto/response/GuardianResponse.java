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
    private Long studentId;
    private Long userId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String relation;
    private String phoneNumber;
    private String email;
    private String occupation;
    private String address;
    private Boolean isPrimary;
    private Boolean isEmergencyContact;
    private Boolean hasUserAccount;
    private String profilePictureUrl;
}