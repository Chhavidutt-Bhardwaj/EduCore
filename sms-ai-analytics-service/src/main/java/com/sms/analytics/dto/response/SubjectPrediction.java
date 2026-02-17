package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectPrediction {
    private String subjectName;
    private Double currentPerformance;
    private Double predictedPerformance;
    private String trend;
    private Double riskLevel;
}
