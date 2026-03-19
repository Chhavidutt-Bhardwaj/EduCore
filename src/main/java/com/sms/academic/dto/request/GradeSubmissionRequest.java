package com.sms.academic.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GradeSubmissionRequest {
    @NotNull(message = "Submission ID is required")
    private Long submissionId;

    @NotNull(message = "Marks obtained is required")
    @DecimalMin(value = "0.0", message = "Marks cannot be negative")
    private BigDecimal marksObtained;

    @Size(max = 2000, message = "Feedback cannot exceed 2000 characters")
    private String feedback;

    @NotNull
    private Long gradedBy;
}
