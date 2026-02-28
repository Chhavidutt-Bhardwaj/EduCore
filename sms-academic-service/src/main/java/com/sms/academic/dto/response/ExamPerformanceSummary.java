package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamPerformanceSummary {
    private Long examId;
    private String examName;
    private BigDecimal totalMarks;
    private BigDecimal marksObtained;
    private Double percentage;
    private String grade;
    private Integer rank;
}
