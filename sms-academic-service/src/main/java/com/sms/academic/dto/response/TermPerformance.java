package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TermPerformance {
    private String termName;
    private List<ExamPerformanceSummary> exams;
    private Double averagePercentage;
    private String overallGrade;
}
