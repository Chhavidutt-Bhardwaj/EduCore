package com.sms.user.dto.request;

import lombok.Data;

@Data
public class UpdateSchoolRequest {
    private String schoolName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String website;
    private String logoUrl;
}