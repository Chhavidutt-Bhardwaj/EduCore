package com.sms.student.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PromoteStudentRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "To section ID is required")
    private Long toSectionId;

    @NotNull(message = "To academic year ID is required")
    private Long toAcademicYearId;

    @NotBlank(message = "Promotion status is required")
    private String promotionStatus; // PROMOTED, DETAINED

    private String remarks;
}
