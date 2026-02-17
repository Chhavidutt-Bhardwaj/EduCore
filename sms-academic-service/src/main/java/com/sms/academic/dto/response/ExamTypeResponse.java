package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// Exam Response DTOs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamTypeResponse {
    private Long id;
    private String examTypeName;
    private String examCode;
    private BigDecimal weightage;
    private String description;
    private Boolean isActive;
}
