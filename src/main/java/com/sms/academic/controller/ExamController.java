package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/exams")
@RequiredArgsConstructor
public class ExamController {
    
    private final ExamService examService;
    
    // Exam Type Management
    @PostMapping("/types")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<ExamTypeResponse>> createExamType(@Valid @RequestBody CreateExamTypeRequest request) {
        log.info("POST /api/academic/exams/types - Type: {}", request.getExamTypeName());
        ApiResponse<ExamTypeResponse> response = examService.createExamType(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<ExamTypeResponse>>> getAllExamTypes() {
        log.info("GET /api/academic/exams/types");
        ApiResponse<List<ExamTypeResponse>> response = examService.getAllExamTypes();
        return ResponseEntity.ok(response);
    }
    
    // Exam Management
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<ExamResponse>> createExam(@Valid @RequestBody CreateExamRequest request) {
        log.info("POST /api/academic/exams - Exam: {}", request.getExamName());
        ApiResponse<ExamResponse> response = examService.createExam(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{examId}")
    public ResponseEntity<ApiResponse<ExamResponse>> getExamById(@PathVariable Long examId) {
        log.info("GET /api/academic/exams/{}", examId);
        ApiResponse<ExamResponse> response = examService.getExamById(examId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamResponse>>> getAllExams(@RequestParam Long academicYearId) {
        log.info("GET /api/academic/exams - AcademicYear: {}", academicYearId);
        ApiResponse<List<ExamResponse>> response = examService.getAllExams(academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{examId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<ExamResponse>> updateExam(
            @PathVariable Long examId,
            @Valid @RequestBody UpdateExamRequest request) {
        log.info("PUT /api/academic/exams/{}", examId);
        ApiResponse<ExamResponse> response = examService.updateExam(examId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{examId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteExam(@PathVariable Long examId) {
        log.info("DELETE /api/academic/exams/{}", examId);
        ApiResponse<Void> response = examService.deleteExam(examId);
        return ResponseEntity.ok(response);
    }
    
    // Exam Schedule
    @PostMapping("/schedules")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<ExamScheduleResponse>> createExamSchedule(
            @Valid @RequestBody CreateExamScheduleRequest request) {
        log.info("POST /api/academic/exams/schedules");
        ApiResponse<ExamScheduleResponse> response = examService.createExamSchedule(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{examId}/schedules")
    public ResponseEntity<ApiResponse<List<ExamScheduleResponse>>> getExamSchedules(@PathVariable Long examId) {
        log.info("GET /api/academic/exams/{}/schedules", examId);
        ApiResponse<List<ExamScheduleResponse>> response = examService.getExamSchedules(examId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/schedules/{scheduleId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<ExamScheduleResponse>> updateExamSchedule(
            @PathVariable Long scheduleId,
            @Valid @RequestBody UpdateExamScheduleRequest request) {
        log.info("PUT /api/academic/exams/schedules/{}", scheduleId);
        ApiResponse<ExamScheduleResponse> response = examService.updateExamSchedule(scheduleId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/schedules/section/{sectionId}")
    public ResponseEntity<ApiResponse<List<ExamScheduleResponse>>> getSectionExamSchedule(
            @PathVariable Long sectionId,
            @RequestParam Long examId) {
        log.info("GET /api/academic/exams/schedules/section/{}", sectionId);
        ApiResponse<List<ExamScheduleResponse>> response = examService.getSectionExamSchedule(sectionId, examId);
        return ResponseEntity.ok(response);
    }
    
    // Marks Entry
    @PostMapping("/marks")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentExamMarkResponse>> enterStudentMarks(
            @Valid @RequestBody EnterStudentMarksRequest request) {
        log.info("POST /api/academic/exams/marks - Student: {}", request.getStudentId());
        ApiResponse<StudentExamMarkResponse> response = examService.enterStudentMarks(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/marks/bulk")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<StudentExamMarkResponse>>> enterBulkMarks(
            @Valid @RequestBody List<EnterStudentMarksRequest> requests) {
        log.info("POST /api/academic/exams/marks/bulk - Count: {}", requests.size());
        ApiResponse<List<StudentExamMarkResponse>> response = examService.enterBulkMarks(requests);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/schedules/{scheduleId}/marks")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<StudentExamMarkResponse>>> getExamScheduleMarks(@PathVariable Long scheduleId) {
        log.info("GET /api/academic/exams/schedules/{}/marks", scheduleId);
        ApiResponse<List<StudentExamMarkResponse>> response = examService.getExamScheduleMarks(scheduleId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/marks/{markId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentExamMarkResponse>> updateStudentMarks(
            @PathVariable Long markId,
            @Valid @RequestBody EnterStudentMarksRequest request) {
        log.info("PUT /api/academic/exams/marks/{}", markId);
        ApiResponse<StudentExamMarkResponse> response = examService.updateStudentMarks(markId, request);
        return ResponseEntity.ok(response);
    }
    
    // Results & Reports
    @PostMapping("/{examId}/publish")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> publishExamResults(@PathVariable Long examId) {
        log.info("POST /api/academic/exams/{}/publish", examId);
        ApiResponse<Void> response = examService.publishExamResults(examId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{examId}/report-card/student/{studentId}")
    public ResponseEntity<ApiResponse<StudentReportCardResponse>> generateReportCard(
            @PathVariable Long examId,
            @PathVariable Long studentId) {
        log.info("GET /api/academic/exams/{}/report-card/student/{}", examId, studentId);
        ApiResponse<StudentReportCardResponse> response = examService.generateReportCard(studentId, examId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{examId}/report-cards/section/{sectionId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<StudentReportCardResponse>>> generateClassReportCards(
            @PathVariable Long examId,
            @PathVariable Long sectionId) {
        log.info("GET /api/academic/exams/{}/report-cards/section/{}", examId, sectionId);
        ApiResponse<List<StudentReportCardResponse>> response = examService.generateClassReportCards(sectionId, examId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{examId}/analytics")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<ExamAnalyticsResponse>> getExamAnalytics(@PathVariable Long examId) {
        log.info("GET /api/academic/exams/{}/analytics", examId);
        ApiResponse<ExamAnalyticsResponse> response = examService.getExamAnalytics(examId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/schedules/{scheduleId}/analytics")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<SubjectAnalyticsResponse>> getSubjectAnalytics(@PathVariable Long scheduleId) {
        log.info("GET /api/academic/exams/schedules/{}/analytics", scheduleId);
        ApiResponse<SubjectAnalyticsResponse> response = examService.getSubjectAnalytics(scheduleId);
        return ResponseEntity.ok(response);
    }
}