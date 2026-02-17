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
public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String academicYear;
    private String gradeName;
    private String sectionName;
    private String rollNumber;
    private LocalDate enrollmentDate;
    private String enrollmentStatus;
}
