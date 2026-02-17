package com.sms.academic.dto.request;

import lombok.Data;

@Data
public class UpdateCurriculumRequest {
    private String chapterName;
    private String description;
    private String learningObjectives;
    private Integer teachingHours;
    private Integer sequenceOrder;
    private Boolean isCompleted;
}
