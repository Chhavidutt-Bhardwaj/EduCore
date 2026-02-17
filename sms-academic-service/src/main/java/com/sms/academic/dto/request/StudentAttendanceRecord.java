package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
class StudentAttendanceRecord {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Attendance status is required")
    private String attendanceStatus;

    private String remarks;
}
