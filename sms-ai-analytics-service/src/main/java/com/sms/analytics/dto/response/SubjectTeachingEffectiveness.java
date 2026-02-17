package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectTeachingEffectiveness {
    private String subjectName;
    private String sectionName;
    private Double effectivenessScore;
    private Double classAveragePerformance;
    private Double improvementRate;
    private Integer studentCount;
}
