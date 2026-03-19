// File: sms-student-service/src/main/java/com/sms/student/dto/request/EnrollStudentRequest.java
package com.sms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollStudentRequest {
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;
    
    @NotNull(message = "Grade ID is required")
    private Long gradeId;
    
    @NotNull(message = "Section ID is required")
    private Long sectionId;
    
    @Size(max = 50)
    private String rollNumber;
    
    @NotNull(message = "Enrollment date is required")
    private LocalDate enrollmentDate;
    
    private String remarks;
}