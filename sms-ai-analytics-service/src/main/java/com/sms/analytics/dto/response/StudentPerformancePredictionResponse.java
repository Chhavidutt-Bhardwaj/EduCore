package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentPerformancePredictionResponse {
    private Long studentId;
    private String studentName;
    private String currentGrade;
    private Double currentGPA;
    private Double predictedNextTermGPA;
    private Double confidenceScore;
    private String performanceTrend; // IMPROVING, STABLE, DECLINING
    private List<SubjectPrediction> subjectPredictions;
    private List<String> strengthAreas;
    private List<String> improvementAreas;
    private List<RecommendedAction> recommendedActions;
}

