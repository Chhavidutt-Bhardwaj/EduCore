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
public class SectionResponse {
    private Long id;
    private String gradeName;
    private String sectionName;
    private String sectionCode;
    private Integer maxStudents;
    private Integer currentStrength;
    private String classTeacherName;
    private Long classTeacherId;
    private String roomNumber;
    private String academicYear;
    private List<SectionSubjectResponse> subjects;
    private Boolean isActive;
}
