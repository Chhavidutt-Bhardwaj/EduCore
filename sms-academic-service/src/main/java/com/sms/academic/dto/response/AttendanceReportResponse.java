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
public class AttendanceReportResponse {
    private Long sectionId;
    private String sectionName;
    private String gradeName;
    private LocalDate date;
    private Integer totalStudents;
    private Integer presentCount;
    private Integer absentCount;
    private Integer leaveCount;
    private Integer lateCount;
    private Double attendancePercentage;
    private List<AttendanceResponse> attendanceRecords;
}
