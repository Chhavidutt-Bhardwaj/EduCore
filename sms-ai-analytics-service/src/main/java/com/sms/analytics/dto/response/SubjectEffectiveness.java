package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectEffectiveness {
    private String subjectName;
    private Double effectivenessScore;
    private Double completionRate;
    private Double averagePerformance;
}
