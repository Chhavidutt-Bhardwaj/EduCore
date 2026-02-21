// File: sms-student-service/src/main/java/com/sms/student/dto/request/TransferStudentRequest.java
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
public class TransferStudentRequest {
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @NotBlank(message = "Transfer school name is required")
    private String transferSchoolName;
    
    @NotNull(message = "Transfer date is required")
    private LocalDate transferDate;
    
    @NotBlank(message = "Reason is required")
    private String reason;
    
    private String remarks;
}