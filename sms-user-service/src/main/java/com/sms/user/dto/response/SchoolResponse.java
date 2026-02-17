package com.sms.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolResponse {
    private Long id;
    private String subdomain;
    private String schoolName;
    private String schoolCode;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String subscriptionPlan;
    private String subscriptionStatus;
    private LocalDateTime trialEndDate;
    private LocalDateTime subscriptionStartDate;
    private LocalDateTime subscriptionEndDate;
    private Integer maxStudents;
    private String logoUrl;
    private String website;
    private Boolean isActive;
    private LocalDateTime createdAt;
}