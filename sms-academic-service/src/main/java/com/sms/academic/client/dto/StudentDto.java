package com.sms.academic.client.dto;

import lombok.Data;

@Data
public class StudentDto {
    private Long id;
    private String admissionNumber;
    private String rollNumber;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private Long schoolId;
    private String currentStatus;
}