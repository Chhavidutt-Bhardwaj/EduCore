package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryResponse {
    private String query;
    private String answer;
    private String responseType; // TEXT, DATA, CHART, TABLE
    private Map<String, Object> data;
    private List<String> suggestions;
    private Double confidenceScore;
}
