package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SubmitAssignmentRequest {
    @NotNull(message = "Assignment ID is required")
    private Long assignmentId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @Size(max = 10000, message = "Submission text cannot exceed 10000 characters")
    private String submissionText;

    private String attachmentUrl;
}
