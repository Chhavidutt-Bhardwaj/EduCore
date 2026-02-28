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
public class ExamAnalyticsResponse {
    private Long examId;
    private String examName;
    private Integer totalStudents;
    private Integer studentsAppeared;
    private Integer studentsAbsent;
    private Integer studentsPassed;
    private Integer studentsFailed;
    private Double passPercentage;
    private Double averagePercentage;
    private Double highestPercentage;
    private Double lowestPercentage;
    private List<GradeDistribution> gradeDistribution;
    private List<SubjectAnalyticsResponse> subjectAnalytics;
}
