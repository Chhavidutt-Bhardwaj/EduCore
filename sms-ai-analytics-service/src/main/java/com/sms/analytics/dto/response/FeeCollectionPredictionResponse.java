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
public class FeeCollectionPredictionResponse {
    private Long academicYearId;
    private String academicYear;
    private Integer month;
    private BigDecimal predictedCollection;
    private BigDecimal actualCollectionToDate;
    private BigDecimal variance;
    private Double confidenceLevel;
    private List<GradeWiseCollectionPrediction> gradeWisePredictions;
}
