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
public class AnomalyDetectionResponse {
    private String dataType;
    private LocalDate detectionDate;
    private List<DetectedAnomaly> anomalies;
    private Integer totalAnomalies;
    private String overallRisk;
}
