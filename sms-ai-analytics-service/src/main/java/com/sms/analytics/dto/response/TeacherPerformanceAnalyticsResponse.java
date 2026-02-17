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
public class TeacherPerformanceAnalyticsResponse {
    private Long teacherId;
    private String teacherName;
    private Double overallEffectivenessScore;
    private List<SubjectTeachingEffectiveness> subjectEffectiveness;
    private Double studentSatisfactionScore;
    private Double classAverageImprovement;
    private List<String> strengths;
    private List<String> developmentAreas;
    private List<ProfessionalDevelopmentRecommendation> recommendations;
}
