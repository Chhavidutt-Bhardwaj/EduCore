package com.sms.academic.dto.request;

import lombok.Data;

@Data
public class UpdateSectionRequest {
    private String sectionName;
    private Integer maxStudents;
    private Long classTeacherId;
    private String roomNumber;
}
