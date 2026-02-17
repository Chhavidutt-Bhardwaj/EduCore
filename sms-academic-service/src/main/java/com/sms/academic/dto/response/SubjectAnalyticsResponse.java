package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectAnalyticsResponse {
    private String subjectName;
    private String examName;
    private String sectionName;
    private Integer totalStudents;
    private Integer studentsAppeared;
    private Double averageMarks;
    private Double averagePercentage;
    private BigDecimal highestMarks;
    private BigDecimal lowestMarks;
    private Integer passCount;
    private Integer failCount;
    private Double passPercentage;
    private List<StudentPerformanceDetail> topPerformers;
    private List<StudentPerformanceDetail> needsAttention;
}
