package com.sms.student.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateApplicationStatusRequest {
    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotBlank(message = "Status is required")
    private String status; // UNDER_REVIEW, APPROVED, REJECTED, etc.

    private String rejectionReason;
    private String remarks;
}
