package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    ApiResponse<AttendanceResponse> markAttendance(MarkAttendanceRequest request, Long markedBy);
    ApiResponse<List<AttendanceResponse>> markBulkAttendance(BulkMarkAttendanceRequest request, Long markedBy);
    ApiResponse<AttendanceResponse> updateAttendance(Long attendanceId, MarkAttendanceRequest request);
    ApiResponse<AttendanceReportResponse> getDailyAttendanceReport(Long sectionId, LocalDate date);
    ApiResponse<List<AttendanceResponse>> getStudentAttendance(Long studentId, LocalDate fromDate, LocalDate toDate);
    ApiResponse<StudentAttendanceHistoryResponse> getStudentAttendanceHistory(Long studentId, LocalDate fromDate, LocalDate toDate);
    ApiResponse<List<AttendanceReportResponse>> getMonthlyAttendanceReport(Long sectionId, Integer month, Integer year);
    
    // Leave Management
    ApiResponse<LeaveApplicationResponse> applyLeave(ApplyLeaveRequest request);
    ApiResponse<LeaveApplicationResponse> approveLeave(ApproveLeaveRequest request, Long approvedBy);
    ApiResponse<List<LeaveApplicationResponse>> getStudentLeaves(Long studentId);
    ApiResponse<List<LeaveApplicationResponse>> getPendingLeaves(Long sectionId);
}