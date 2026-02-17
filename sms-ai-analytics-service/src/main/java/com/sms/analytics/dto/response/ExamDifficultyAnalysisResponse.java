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
public class ExamDifficultyAnalysisResponse {
    private String examName;
    private Double difficultyScore;
    private String difficultyLevel;
    private Double averageScore;
    private Double standardDeviation;
    private List<SubjectDifficultyScore> subjectScores;
    private String reliabilityScore;
    private List<String> observations;
    private List<String> recommendations;
}
