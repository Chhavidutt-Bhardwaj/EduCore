// File: sms-student-service/src/main/java/com/sms/student/dto/request/UploadDocumentRequest.java
package com.sms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadDocumentRequest {
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @NotBlank(message = "Document type is required")
    @Pattern(regexp = "BIRTH_CERTIFICATE|TRANSFER_CERTIFICATE|REPORT_CARD|ID_PROOF|ADDRESS_PROOF|PHOTO|MEDICAL_CERTIFICATE|CASTE_CERTIFICATE|INCOME_CERTIFICATE|OTHER", 
             message = "Invalid document type")
    private String documentType;
    
    @NotBlank(message = "Document name is required")
    @Size(max = 255)
    private String documentName;
    
    @NotBlank(message = "Document URL is required")
    @Size(max = 500)
    private String documentUrl;
    
    private Long fileSize;
    
    @Size(max = 50)
    private String fileType;
    
    private String description;

    @NotBlank
    @NotNull
    private Long uploadedBy;
}