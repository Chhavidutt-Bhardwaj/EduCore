package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PromoteStudentRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Current exam ID is required (used for eligibility check)")
    private Long examId;

    @NotNull(message = "To section ID is required")
    private Long toSectionId;

    @NotNull(message = "To academic year ID is required")
    private Long toAcademicYearId;

    // PROMOTED or DETAINED
    @NotBlank(message = "Promotion status is required: PROMOTED or DETAINED")
    private String promotionStatus;

    private String remarks;

    /**
     * When true, bypasses eligibility checks (principal override).
     */
    private Boolean forcePromote = false;
}