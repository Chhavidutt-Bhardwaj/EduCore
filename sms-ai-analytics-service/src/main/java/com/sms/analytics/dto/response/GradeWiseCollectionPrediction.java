package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeWiseCollectionPrediction {
    private String gradeName;
    private BigDecimal predictedAmount;
    private Double collectionProbability;
}
