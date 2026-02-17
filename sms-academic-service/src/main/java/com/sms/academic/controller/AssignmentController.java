package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/assignments")
@RequiredArgsConstructor
public class AssignmentController {
    
    private final AssignmentService assignmentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> createAssignment(
            @Valid @RequestBody CreateAssignmentRequest request) {
        log.info("POST /api/academic/assignments - Title: {}", request.getTitle());
        ApiResponse<AssignmentResponse> response = assignmentService.createAssignment(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{assignmentId}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> getAssignmentById(@PathVariable Long assignmentId) {
        log.info("GET /api/academic/assignments/{}", assignmentId);
        ApiResponse<AssignmentResponse> response = assignmentService.getAssignmentById(assignmentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getAssignmentsBySection(
            @PathVariable Long sectionId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("GET /api/academic/assignments/section/{}", sectionId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("assignmentDate").descending());
        ApiResponse<List<AssignmentResponse>> response = assignmentService.getAssignmentsBySection(sectionId, subjectId, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getTeacherAssignments(
            @PathVariable Long teacherId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("GET /api/academic/assignments/teacher/{}", teacherId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("assignmentDate").descending());
        ApiResponse<List<AssignmentResponse>> response = assignmentService.getTeacherAssignments(teacherId, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getStudentAssignments(
            @PathVariable Long studentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("GET /api/academic/assignments/student/{}", studentId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("dueDate").ascending());
        ApiResponse<List<AssignmentResponse>> response = assignmentService.getStudentAssignments(studentId, status, pageable);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> updateAssignment(
            @PathVariable Long assignmentId,
            @Valid @RequestBody UpdateAssignmentRequest request) {
        log.info("PUT /api/academic/assignments/{}", assignmentId);
        ApiResponse<AssignmentResponse> response = assignmentService.updateAssignment(assignmentId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> deleteAssignment(@PathVariable Long assignmentId) {
        log.info("DELETE /api/academic/assignments/{}", assignmentId);
        ApiResponse<Void> response = assignmentService.deleteAssignment(assignmentId);
        return ResponseEntity.ok(response);
    }
    
    // Submissions
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<AssignmentSubmissionResponse>> submitAssignment(
            @Valid @RequestBody SubmitAssignmentRequest request) {
        log.info("POST /api/academic/assignments/submit - Assignment: {}", request.getAssignmentId());
        ApiResponse<AssignmentSubmissionResponse> response = assignmentService.submitAssignment(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/submissions/grade")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AssignmentSubmissionResponse>> gradeSubmission(
            @Valid @RequestBody GradeSubmissionRequest request) {
        log.info("POST /api/academic/assignments/submissions/grade - Submission: {}", request.getSubmissionId());
        ApiResponse<AssignmentSubmissionResponse> response = assignmentService.gradeSubmission(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{assignmentId}/submissions")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<AssignmentSubmissionResponse>>> getAssignmentSubmissions(
            @PathVariable Long assignmentId) {
        log.info("GET /api/academic/assignments/{}/submissions", assignmentId);
        ApiResponse<List<AssignmentSubmissionResponse>> response = assignmentService.getAssignmentSubmissions(assignmentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{assignmentId}/submissions/student/{studentId}")
    public ResponseEntity<ApiResponse<AssignmentSubmissionResponse>> getStudentSubmission(
            @PathVariable Long assignmentId,
            @PathVariable Long studentId) {
        log.info("GET /api/academic/assignments/{}/submissions/student/{}", assignmentId, studentId);
        ApiResponse<AssignmentSubmissionResponse> response = assignmentService.getStudentSubmission(assignmentId, studentId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/submissions/{submissionId}")
    public ResponseEntity<ApiResponse<AssignmentSubmissionResponse>> updateSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody UpdateSubmissionRequest request) {
        log.info("PUT /api/academic/assignments/submissions/ {}", submissionId);
        ApiResponse<AssignmentSubmissionResponse> response = assignmentService.updateSubmission(submissionId, request);
        return ResponseEntity.ok(response);
    }
}