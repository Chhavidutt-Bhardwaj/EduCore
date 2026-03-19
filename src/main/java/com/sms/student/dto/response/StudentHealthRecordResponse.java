package com.sms.student.dto.response;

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
public class StudentHealthRecordResponse {
    
    private Long id;
    private Long studentId;
    private String studentName;
    private BigDecimal height;
    private BigDecimal weight;
    private String allergies;
    private String medicalConditions;
    private String medications;
    private String immunizationRecords;
    private String emergencyInstructions;
    private String doctorName;
    private String doctorPhone;
    private LocalDateTime lastCheckupDate;
    private LocalDateTime lastUpdated;
}