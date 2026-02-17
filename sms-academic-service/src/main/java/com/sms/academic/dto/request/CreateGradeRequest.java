package com.sms.academic.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// Grade & Section DTOs
@Data
public class CreateGradeRequest {
    @NotBlank(message = "Grade name is required")
    private String gradeName;

    @NotBlank(message = "Grade code is required")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Grade code must contain only uppercase letters, numbers, and underscores")
    private String gradeCode;

    @NotNull(message = "Grade order is required")
    @Min(value = 1, message = "Grade order must be at least 1")
    private Integer gradeOrder;

    private String description;
}
