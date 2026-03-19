package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Curriculum Response DTOs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurriculumResponse {
    private Long id;
    private String subjectName;
    private String gradeName;
    private String academicYear;
    private String termName;
    private String chapterName;
    private Integer chapterNumber;
    private String description;
    private String learningObjectives;
    private Integer teachingHours;
    private Integer sequenceOrder;
    private Boolean isCompleted;
}
