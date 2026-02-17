package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetectedAnomaly {
    private String anomalyType;
    private String description;
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW
    private LocalDate detectedDate;
    private Map<String, Object> details;
    private List<String> possibleCauses;
    private List<String> recommendedActions;
}
