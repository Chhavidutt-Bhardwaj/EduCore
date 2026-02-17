package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveApplicationResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Integer totalDays;
    private String reason;
    private String attachmentUrl;
    private String status; // PENDING, APPROVED, REJECTED
    private String approvedByName;
    private LocalDate approvedDate;
    private String remarks;
    private LocalDateTime appliedAt;
}
