package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

// Grading Scale DTOs
@Data
public class CreateGradingScaleRequest {
    @NotBlank(message = "Scale name is required")
    private String scaleName;

    private String description;
    private Boolean isDefault = false;

    @NotNull(message = "Grade details are required")
    @Size(min = 1, message = "At least one grade detail is required")
    private List<GradeScaleDetailRequest> gradeDetails;
}
