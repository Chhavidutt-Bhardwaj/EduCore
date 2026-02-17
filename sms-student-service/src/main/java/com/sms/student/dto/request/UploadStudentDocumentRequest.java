package com.sms.student.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UploadStudentDocumentRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Document type is required")
    private String documentType;

    @NotBlank(message = "Document name is required")
    private String documentName;

    @NotBlank(message = "Document URL is required")
    private String documentUrl;

    private String documentNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
}
