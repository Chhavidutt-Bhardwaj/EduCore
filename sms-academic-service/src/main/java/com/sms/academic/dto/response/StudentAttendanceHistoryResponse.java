package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAttendanceHistoryResponse {
    private Long studentId;
    private String studentName;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Integer totalDays;
    private Integer presentDays;
    private Integer absentDays;
    private Integer leaveDays;
    private Integer lateDays;
    private Double attendancePercentage;
    private List<AttendanceResponse> records;
}
