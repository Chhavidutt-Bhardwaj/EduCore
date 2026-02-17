package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentListResponse {
    private Long id;
    private String admissionNumber;
    private String rollNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gradeName;
    private String sectionName;
    private String currentStatus;
    private String studentPhotoUrl;
}
