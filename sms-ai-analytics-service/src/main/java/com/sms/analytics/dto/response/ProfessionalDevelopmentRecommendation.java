package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfessionalDevelopmentRecommendation {
    private String skillArea;
    private String recommendation;
    private String trainingType;
    private String priority;
}
