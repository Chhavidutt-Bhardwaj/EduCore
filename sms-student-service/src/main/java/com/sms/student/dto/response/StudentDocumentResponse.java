package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDocumentResponse {
    private Long id;
    private String documentType;
    private String documentName;
    private String documentUrl;
    private String documentNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String uploadedByName;
    private LocalDateTime uploadedAt;
}
