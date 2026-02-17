package com.sms.academic.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

// Exam DTOs
@Data
public class CreateExamTypeRequest {
    @NotBlank(message = "Exam type name is required")
    private String examTypeName;

    @NotBlank(message = "Exam code is required")
    private String examCode;

    @DecimalMin(value = "0.0", message = "Weightage cannot be negative")
    @DecimalMax(value = "100.0", message = "Weightage cannot exceed 100")
    private BigDecimal weightage;

    private String description;
}
