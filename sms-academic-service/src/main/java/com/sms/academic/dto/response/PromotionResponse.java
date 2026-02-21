package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String fromGrade;
    private String fromSection;
    private String fromAcademicYear;
    private String toGrade;
    private String toSection;
    private String toAcademicYear;
    private String promotionStatus;   // PROMOTED / DETAINED
    private Double examPercentage;
    private Double attendancePercentage;
    private String remarks;
    private LocalDateTime promotedAt;
}