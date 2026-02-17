package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class SubjectAnalyticsSummary {
    private String subjectName;
    private Double averagePercentage;
    private Double highestPercentage;
    private Double lowestPercentage;
    private Integer passCount;
    private Integer failCount;
}
