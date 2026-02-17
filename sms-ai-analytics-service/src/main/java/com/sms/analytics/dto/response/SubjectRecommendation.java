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
public class SubjectRecommendation {
    private String subjectName;
    private String description;
    private Double recommendationScore;
    private List<String> reasons;
    private List<String> careerPaths;
    private String difficultyLevel;
}
