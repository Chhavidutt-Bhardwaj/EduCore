package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveLeaveRequest {
    @NotNull(message = "Leave application ID is required")
    private Long leaveApplicationId;

    @NotBlank(message = "Status is required")
    private String status; // APPROVED, REJECTED

    private String remarks;
}
