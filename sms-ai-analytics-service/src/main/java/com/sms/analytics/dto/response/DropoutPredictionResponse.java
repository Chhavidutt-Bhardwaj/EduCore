package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DropoutPredictionResponse {
    private Long studentId;
    private String studentName;
    private Double dropoutProbability;
    private String riskCategory; // CRITICAL, HIGH, MODERATE, LOW
    private List<DropoutIndicator> indicators;
    private List<RetentionStrategy> retentionStrategies;
    private LocalDate lastAssessmentDate;
}
