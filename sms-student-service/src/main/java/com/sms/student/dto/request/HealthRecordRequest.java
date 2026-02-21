// File: sms-student-service/src/main/java/com/sms/student/dto/request/HealthRecordRequest.java
package com.sms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecordRequest {
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @DecimalMin(value = "0.0", message = "Height must be positive")
    private BigDecimal height;
    
    @DecimalMin(value = "0.0", message = "Weight must be positive")
    private BigDecimal weight;
    
    private String allergies;
    
    private String medicalConditions;
    
    private String medications;
    
    private String immunizationRecords;
    
    private String emergencyInstructions;
    
    @Size(max = 200)
    private String doctorName;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
    private String doctorPhone;
    
    private LocalDateTime lastCheckupDate;
}