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
public class TrendInsight {
    private String trendName;
    private String category; // ACADEMIC, FINANCIAL, ATTENDANCE, ENROLLMENT
    private String description;
    private String direction; // UPWARD, DOWNWARD, STABLE
    private Double changePercentage;
    private String significance; // HIGH, MEDIUM, LOW
    private List<DataPoint> dataPoints;
    private List<String> insights;
}
