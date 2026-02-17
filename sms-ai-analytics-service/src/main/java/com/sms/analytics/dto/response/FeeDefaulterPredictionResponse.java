package com.sms.analytics.dto.response;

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
public class FeeDefaulterPredictionResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String gradeName;
    private BigDecimal outstandingAmount;
    private Double defaultProbability;
    private String riskLevel;
    private List<String> indicators;
    private List<String> recommendedActions;
}
