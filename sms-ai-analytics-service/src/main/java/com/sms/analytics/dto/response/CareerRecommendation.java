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
public class CareerRecommendation {
    private String careerPath;
    private String description;
    private Double matchScore;
    private List<String> requiredSkills;
    private List<String> recommendedSubjects;
    private List<String> developmentAreas;
    private String salaryRange;
    private String growthProspects;
}
