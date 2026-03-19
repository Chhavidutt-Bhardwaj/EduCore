package com.sms.academic.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GradeScaleDetailRequest {
    @NotBlank(message = "Grade letter is required")
    private String gradeLetter;

    @NotNull(message = "Minimum percentage is required")
    @DecimalMin(value = "0.0", message = "Percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    private BigDecimal minPercentage;

    @NotNull(message = "Maximum percentage is required")
    @DecimalMin(value = "0.0", message = "Percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    private BigDecimal maxPercentage;

    @DecimalMin(value = "0.0", message = "Grade point cannot be negative")
    @DecimalMax(value = "10.0", message = "Grade point cannot exceed 10")
    private BigDecimal gradePoint;

    private String description;

    @Min(value = 1, message = "Sequence order must be at least 1")
    private Integer sequenceOrder;
}
