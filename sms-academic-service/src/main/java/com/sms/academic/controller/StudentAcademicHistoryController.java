package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.StudentAcademicHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/student-history")
@RequiredArgsConstructor
public class StudentAcademicHistoryController {
    
    private final StudentAcademicHistoryService historyService;
    
    @GetMapping("/{studentId}/profile")
    public ResponseEntity<ApiResponse<StudentAcademicProfileResponse>> getStudentAcademicProfile(
            @PathVariable Long studentId) {
        log.info("GET /api/academic/student-history/{}/profile", studentId);
        ApiResponse<StudentAcademicProfileResponse> response = historyService.getStudentAcademicProfile(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/history")
    public ResponseEntity<ApiResponse<List<AcademicYearSummaryResponse>>> getStudentAcademicHistory(
            @PathVariable Long studentId) {
        log.info("GET /api/academic/student-history/{}/history", studentId);
        ApiResponse<List<AcademicYearSummaryResponse>> response = historyService.getStudentAcademicHistory(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/term-performance")
    public ResponseEntity<ApiResponse<TermWisePerformanceResponse>> getTermWisePerformance(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/student-history/{}/term-performance", studentId);
        ApiResponse<TermWisePerformanceResponse> response = historyService.getTermWisePerformance(studentId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/subject-performance")
    public ResponseEntity<ApiResponse<SubjectWisePerformanceResponse>> getSubjectWisePerformance(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/student-history/{}/subject-performance", studentId);
        ApiResponse<SubjectWisePerformanceResponse> response = historyService.getSubjectWisePerformance(studentId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/attendance-summary")
    public ResponseEntity<ApiResponse<AttendanceSummaryResponse>> getAttendanceSummary(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/student-history/{}/attendance-summary", studentId);
        ApiResponse<AttendanceSummaryResponse> response = historyService.getAttendanceSummary(studentId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/exam-history")
    public ResponseEntity<ApiResponse<List<ExamPerformanceResponse>>> getExamPerformanceHistory(
            @PathVariable Long studentId) {
        log.info("GET /api/academic/student-history/{}/exam-history", studentId);
        ApiResponse<List<ExamPerformanceResponse>> response = historyService.getExamPerformanceHistory(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/assignment-performance")
    public ResponseEntity<ApiResponse<List<AssignmentPerformanceResponse>>> getAssignmentPerformance(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/student-history/{}/assignment-performance", studentId);
        ApiResponse<List<AssignmentPerformanceResponse>> response = historyService.getAssignmentPerformance(studentId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/ranking")
    public ResponseEntity<ApiResponse<StudentRankingResponse>> getStudentRanking(
            @PathVariable Long studentId,
            @RequestParam Long examId) {
        log.info("GET /api/academic/student-history/{}/ranking", studentId);
        ApiResponse<StudentRankingResponse> response = historyService.getStudentRanking(studentId, examId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/progress-report")
    @PreAuthorize("hasAnyRole('STUDENT', 'PARENT', 'TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentProgressReportResponse>> generateProgressReport(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/student-history/{}/progress-report", studentId);
        ApiResponse<StudentProgressReportResponse> response = historyService.generateProgressReport(studentId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}/transcript")
    @PreAuthorize("hasAnyRole('STUDENT', 'PARENT', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentTranscriptResponse>> generateTranscript(
            @PathVariable Long studentId) {
        log.info("GET /api/academic/student-history/{}/transcript", studentId);
        ApiResponse<StudentTranscriptResponse> response = historyService.generateTranscript(studentId);
        return ResponseEntity.ok(response);
    }
}