package com.sms.academic.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateExamRequest {
    private String examName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate resultPublishDate;
    private String remarks;
}
