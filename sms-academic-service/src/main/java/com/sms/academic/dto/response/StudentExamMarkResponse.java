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
public class StudentExamMarkResponse {
    private Long id;
    private String studentName;
    private String admissionNumber;
    private String rollNumber;
    private BigDecimal marksObtained;
    private BigDecimal totalMarks;
    private Double percentage;
    private String gradeLetter;
    private BigDecimal gradePoint;
    private Boolean isAbsent;
    private String remarks;
    private String enteredByName;
    private LocalDateTime enteredAt;
}
