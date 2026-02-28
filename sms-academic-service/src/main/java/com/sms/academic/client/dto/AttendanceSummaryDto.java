package com.sms.academic.client.dto;

import lombok.Data;
import java.util.List;

@Data
public class AttendanceSummaryDto {
    private Long studentId;
    private String academicYear;
    private int totalDays;
    private int presentDays;
    private int absentDays;
    private int leaveDays;
    private int lateDays;
    private double attendancePercentage;
    private List<MonthlyAttendanceDto> monthlyAttendance;

    @Data
    public static class MonthlyAttendanceDto {
        private String month;
        private int totalDays;
        private int presentDays;
        private double percentage;
    }
}