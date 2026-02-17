package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionSubjectResponse {
    private Long id;
    private String sectionName;
    private String gradeName;
    private String subjectName;
    private String teacherName;
    private Long teacherId;
    private Integer periodsPerWeek;
    private String academicYear;
    private String termName;
}
