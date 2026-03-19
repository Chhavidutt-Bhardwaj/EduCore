package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurriculumProgressResponse {
    private String subjectName;
    private String sectionName;
    private Integer totalChapters;
    private Integer completedChapters;
    private Integer pendingChapters;
    private Double completionPercentage;
    private Integer totalTeachingHours;
    private Integer hoursCompleted;
    private List<CurriculumResponse> curriculum;
}
