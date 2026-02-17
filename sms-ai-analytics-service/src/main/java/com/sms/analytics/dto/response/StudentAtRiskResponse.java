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
public class StudentAtRiskResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String riskLevel; // HIGH, MEDIUM, LOW
    private Double riskScore;
    private List<RiskFactor> riskFactors;
    private List<String> interventionSuggestions;
}
