package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDifficultyScore {
    private String subjectName;
    private Double difficultyScore;
    private Double averageMarks;
    private Double passPercentage;
}
