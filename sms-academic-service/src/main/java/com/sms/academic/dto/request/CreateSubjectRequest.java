package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// Subject DTOs
@Data
public class CreateSubjectRequest {
    @NotBlank(message = "Subject name is required")
    private String subjectName;

    @NotBlank(message = "Subject code is required")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Subject code must contain only uppercase letters, numbers, and underscores")
    private String subjectCode;

    private String subjectType; // CORE, ELECTIVE, CO_CURRICULAR
    private String description;
}
