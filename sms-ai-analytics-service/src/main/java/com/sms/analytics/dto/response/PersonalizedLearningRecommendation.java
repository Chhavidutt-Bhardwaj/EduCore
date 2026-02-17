package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalizedLearningRecommendation {
    private String recommendationType; // VIDEO, READING, PRACTICE, PROJECT
    private String title;
    private String description;
    private String subject;
    private String difficultyLevel;
    private Integer estimatedDuration;
    private String resourceUrl;
    private Double relevanceScore;
    private String reason;
}
