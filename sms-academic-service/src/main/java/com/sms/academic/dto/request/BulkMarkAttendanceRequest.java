package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class BulkMarkAttendanceRequest {
    @NotNull(message = "Section ID is required")
    private Long sectionId;

    @NotNull(message = "Attendance date is required")
    private LocalDate attendanceDate;

    @NotNull(message = "Attendance records are required")
    @Size(min = 1, message = "At least one attendance record is required")
    private List<StudentAttendanceRecord> attendanceRecords;
}
