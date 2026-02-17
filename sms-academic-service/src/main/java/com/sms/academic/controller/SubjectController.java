package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/subjects")
@RequiredArgsConstructor
public class SubjectController {
    
    private final SubjectService subjectService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<SubjectResponse>> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        log.info("POST /api/academic/subjects - Subject: {}", request.getSubjectName());
        ApiResponse<SubjectResponse> response = subjectService.createSubject(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{subjectId}")
    public ResponseEntity<ApiResponse<SubjectResponse>> getSubjectById(@PathVariable Long subjectId) {
        log.info("GET /api/academic/subjects/{}", subjectId);
        ApiResponse<SubjectResponse> response = subjectService.getSubjectById(subjectId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getAllSubjects() {
        log.info("GET /api/academic/subjects");
        ApiResponse<List<SubjectResponse>> response = subjectService.getAllSubjects();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{subjectId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<SubjectResponse>> updateSubject(
            @PathVariable Long subjectId,
            @Valid @RequestBody CreateSubjectRequest request) {
        log.info("PUT /api/academic/subjects/{}", subjectId);
        ApiResponse<SubjectResponse> response = subjectService.updateSubject(subjectId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{subjectId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSubject(@PathVariable Long subjectId) {
        log.info("DELETE /api/academic/subjects/{}", subjectId);
        ApiResponse<Void> response = subjectService.deleteSubject(subjectId);
        return ResponseEntity.ok(response);
    }
    
    // Grade-Subject Mapping
    @PostMapping("/assign-to-grade")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GradeSubjectResponse>> assignSubjectToGrade(
            @Valid @RequestBody AssignSubjectToGradeRequest request) {
        log.info("POST /api/academic/subjects/assign-to-grade");
        ApiResponse<GradeSubjectResponse> response = subjectService.assignSubjectToGrade(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/grade/{gradeId}")
    public ResponseEntity<ApiResponse<List<GradeSubjectResponse>>> getGradeSubjects(
            @PathVariable Long gradeId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/subjects/grade/{}", gradeId);
        ApiResponse<List<GradeSubjectResponse>> response = subjectService.getGradeSubjects(gradeId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/grade-subject/{gradeSubjectId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> removeSubjectFromGrade(@PathVariable Long gradeSubjectId) {
        log.info("DELETE /api/academic/subjects/grade-subject/{}", gradeSubjectId);
        ApiResponse<Void> response = subjectService.removeSubjectFromGrade(gradeSubjectId);
        return ResponseEntity.ok(response);
    }
    
    // Section-Subject-Teacher Assignment
    @PostMapping("/assign-to-section")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<SectionSubjectResponse>> assignSubjectToSection(
            @Valid @RequestBody AssignSubjectToSectionRequest request) {
        log.info("POST /api/academic/subjects/assign-to-section");
        ApiResponse<SectionSubjectResponse> response = subjectService.assignSubjectToSection(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<ApiResponse<List<SectionSubjectResponse>>> getSectionSubjects(@PathVariable Long sectionId) {
        log.info("GET /api/academic/subjects/section/{}", sectionId);
        ApiResponse<List<SectionSubjectResponse>> response = subjectService.getSectionSubjects(sectionId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/section-subject/{sectionSubjectId}/teacher")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> updateSectionSubjectTeacher(
            @PathVariable Long sectionSubjectId,
            @RequestParam Long teacherId) {
        log.info("PUT /api/academic/subjects/section-subject/{}/teacher", sectionSubjectId);
        ApiResponse<Void> response = subjectService.updateSectionSubjectTeacher(sectionSubjectId, teacherId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<ApiResponse<List<SectionSubjectResponse>>> getTeacherSubjects(@PathVariable Long teacherId) {
        log.info("GET /api/academic/subjects/teacher/{}", teacherId);
        ApiResponse<List<SectionSubjectResponse>> response = subjectService.getTeacherSubjects(teacherId);
        return ResponseEntity.ok(response);
    }
}