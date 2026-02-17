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
public class CurriculumEffectivenessResponse {
    private String gradeName;
    private String academicYear;
    private Double overallEffectivenessScore;
    private List<SubjectEffectiveness> subjectEffectiveness;
    private Double studentEngagementScore;
    private Double learningOutcomeAchievement;
    private List<String> effectiveElements;
    private List<String> improvementAreas;
    private List<CurriculumRecommendation> recommendations;
}
