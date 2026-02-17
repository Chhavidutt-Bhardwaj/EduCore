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
public class SubjectDifficultyAnalysisResponse {
    private String subjectName;
    private String academicYear;
    private Double difficultyScore;
    private String difficultyLevel; // VERY_EASY, EASY, MODERATE, DIFFICULT, VERY_DIFFICULT
    private Double averagePassRate;
    private Double averageScore;
    private List<TopicDifficulty> topicDifficulties;
    private List<String> challengingAreas;
    private List<String> recommendations;
}
