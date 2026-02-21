// File: sms-student-service/src/main/java/com/sms/student/dto/response/StudentEnrollmentResponse.java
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
public class StudentEnrollmentResponse {
    
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private Long academicYearId;
    private String academicYearName;
    private Long gradeId;
    private String gradeName;
    private Long sectionId;
    private String sectionName;
    private String rollNumber;
    private LocalDate enrollmentDate;
    private Boolean isCurrent;
    private String remarks;
}