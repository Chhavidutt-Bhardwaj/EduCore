package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentSubmissionResponse {
    private Long id;
    private Long assignmentId;
    private String assignmentTitle;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private LocalDateTime submissionDate;
    private String submissionText;
    private String attachmentUrl;
    private BigDecimal marksObtained;
    private BigDecimal maxMarks;
    private Double percentage;
    private String feedback;
    private String gradedByName;
    private LocalDateTime gradedAt;
    private String status; // PENDING, SUBMITTED, GRADED, LATE
    private Boolean isLate;
}
