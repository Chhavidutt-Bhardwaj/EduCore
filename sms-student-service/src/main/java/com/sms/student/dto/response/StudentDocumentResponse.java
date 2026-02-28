package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDocumentResponse {
    
    private Long id;
    private Long studentId;
    private String documentType;
    private String documentName;
    private String documentUrl;
    private Long fileSize;
    private String fileType;
    private String description;
    private String uploadedByName;
    private LocalDateTime uploadedAt;
}