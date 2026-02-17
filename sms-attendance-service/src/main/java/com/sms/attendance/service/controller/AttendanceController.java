package com.sms.attendance.service.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    
    private final AttendanceService attendanceService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @Valid @RequestBody MarkAttendanceRequest request,
            Authentication authentication) {
        Long markedBy = Long.parseLong(authentication.getName());
        log.info("POST /api/academic/attendance - Student: {}", request.getStudentId());
        ApiResponse<AttendanceResponse> response = attendanceService.markAttendance(request, markedBy);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> markBulkAttendance(
            @Valid @RequestBody BulkMarkAttendanceRequest request,
            Authentication authentication) {
        Long markedBy = Long.parseLong(authentication.getName());
        log.info("POST /api/academic/attendance/bulk - Section: {}, Count: {}", 
            request.getSectionId(), request.getAttendanceRecords().size());
        ApiResponse<List<AttendanceResponse>> response = attendanceService.markBulkAttendance(request, markedBy);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{attendanceId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(
            @PathVariable Long attendanceId,
            @Valid @RequestBody MarkAttendanceRequest request) {
        log.info("PUT /api/academic/attendance/{}", attendanceId);
        ApiResponse<AttendanceResponse> response = attendanceService.updateAttendance(attendanceId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/section/{sectionId}/daily")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AttendanceReportResponse>> getDailyAttendanceReport(
            @PathVariable Long sectionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("GET /api/academic/attendance/section/{}/daily - Date: {}", sectionId, date);
        ApiResponse<AttendanceReportResponse> response = attendanceService.getDailyAttendanceReport(sectionId, date);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getStudentAttendance(
            @PathVariable Long studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        log.info("GET /api/academic/attendance/student/{}", studentId);
        ApiResponse<List<AttendanceResponse>> response = attendanceService.getStudentAttendance(studentId, fromDate, toDate);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}/history")
    public ResponseEntity<ApiResponse<StudentAttendanceHistoryResponse>> getStudentAttendanceHistory(
            @PathVariable Long studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        log.info("GET /api/academic/attendance/student/{}/history", studentId);
        ApiResponse<StudentAttendanceHistoryResponse> response = 
            attendanceService.getStudentAttendanceHistory(studentId, fromDate, toDate);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/section/{sectionId}/monthly")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<AttendanceReportResponse>>> getMonthlyAttendanceReport(
            @PathVariable Long sectionId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        log.info("GET /api/academic/attendance/section/{}/monthly - Month: {}, Year: {}", sectionId, month, year);
        ApiResponse<List<AttendanceReportResponse>> response = 
            attendanceService.getMonthlyAttendanceReport(sectionId, month, year);
        return ResponseEntity.ok(response);
    }
    
    // Leave Management
    @PostMapping("/leave/apply")
    public ResponseEntity<ApiResponse<LeaveApplicationResponse>> applyLeave(
            @Valid @RequestBody ApplyLeaveRequest request) {
        log.info("POST /api/academic/attendance/leave/apply - Student: {}", request.getStudentId());
        ApiResponse<LeaveApplicationResponse> response = attendanceService.applyLeave(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/leave/approve")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<LeaveApplicationResponse>> approveLeave(
            @Valid @RequestBody ApproveLeaveRequest request,
            Authentication authentication) {
        Long approvedBy = Long.parseLong(authentication.getName());
        log.info("POST /api/academic/attendance/leave/approve - Leave ID: {}", request.getLeaveApplicationId());
        ApiResponse<LeaveApplicationResponse> response = attendanceService.approveLeave(request, approvedBy);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/leave/student/{studentId}")
    public ResponseEntity<ApiResponse<List<LeaveApplicationResponse>>> getStudentLeaves(@PathVariable Long studentId) {
        log.info("GET /api/academic/attendance/leave/student/{}", studentId);
        ApiResponse<List<LeaveApplicationResponse>> response = attendanceService.getStudentLeaves(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/leave/section/{sectionId}/pending")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<LeaveApplicationResponse>>> getPendingLeaves(@PathVariable Long sectionId) {
        log.info("GET /api/academic/attendance/leave/section/{}/pending", sectionId);
        ApiResponse<List<LeaveApplicationResponse>> response = attendanceService.getPendingLeaves(sectionId);
        return ResponseEntity.ok(response);
    }
}