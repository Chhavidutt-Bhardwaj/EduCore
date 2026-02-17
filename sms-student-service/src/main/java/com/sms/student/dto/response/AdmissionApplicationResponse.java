package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionApplicationResponse {
    private Long id;
    private String applicationNumber;
    private LocalDate applicationDate;
    private String academicYear;
    private String gradeName;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String email;
    private String phone;
    private String fatherName;
    private String motherName;
    private String applicationStatus;
    private LocalDate interviewDate;
    private String interviewRemarks;
    private LocalDate approvedDate;
    private String approvedByName;
}
