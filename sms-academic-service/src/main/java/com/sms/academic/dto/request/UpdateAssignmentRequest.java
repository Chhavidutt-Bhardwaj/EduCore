package com.sms.academic.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateAssignmentRequest {
    private String title;
    private String description;
    private LocalDate dueDate;
    private BigDecimal maxMarks;
    private String attachmentUrl;
}
