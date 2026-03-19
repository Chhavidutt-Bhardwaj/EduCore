package com.sms.student.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoteStudentRequest {
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @NotNull(message = "New academic year ID is required")
    private Long newAcademicYearId;
    
    @NotNull(message = "New grade ID is required")
    private Long newGradeId;
    
    @NotNull(message = "New section ID is required")
    private Long newSectionId;
    
    private String rollNumber;
    
    private String remarks;
}