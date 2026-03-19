package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.CreateCurriculumRequest;
import com.sms.academic.dto.request.UpdateCurriculumRequest;
import com.sms.academic.dto.response.CurriculumProgressResponse;
import com.sms.academic.dto.response.CurriculumResponse;
import com.sms.academic.service.CurriculumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/curriculum")
@RequiredArgsConstructor
public class CurriculumController {
    
    private final CurriculumService curriculumService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<CurriculumResponse>> createCurriculumItem(
            @Valid @RequestBody CreateCurriculumRequest request) {
        log.info("POST /api/academic/curriculum");
        ApiResponse<CurriculumResponse> response = curriculumService.createCurriculumItem(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/grade-subject/{gradeSubjectId}")
    public ResponseEntity<ApiResponse<List<CurriculumResponse>>> getGradeSubjectCurriculum(
            @PathVariable Long gradeSubjectId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/curriculum/grade-subject/{}", gradeSubjectId);
        ApiResponse<List<CurriculumResponse>> response = curriculumService.getGradeSubjectCurriculum(gradeSubjectId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<ApiResponse<List<CurriculumResponse>>> getSectionCurriculum(
            @PathVariable Long sectionId,
            @RequestParam Long subjectId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/curriculum/section/{}", sectionId);
        ApiResponse<List<CurriculumResponse>> response = curriculumService.getSectionCurriculum(sectionId, subjectId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{curriculumId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<CurriculumResponse>> updateCurriculumItem(
            @PathVariable Long curriculumId,
            @Valid @RequestBody UpdateCurriculumRequest request) {
        log.info("PUT /api/academic/curriculum/{}", curriculumId);
        ApiResponse<CurriculumResponse> response = curriculumService.updateCurriculumItem(curriculumId, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{curriculumId}/complete")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> markCurriculumComplete(@PathVariable Long curriculumId) {
        log.info("PUT /api/academic/curriculum/{}/complete", curriculumId);
        ApiResponse<Void> response = curriculumService.markCurriculumComplete(curriculumId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{curriculumId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> deleteCurriculumItem(@PathVariable Long curriculumId) {
        log.info("DELETE /api/academic/curriculum/{}", curriculumId);
        ApiResponse<Void> response = curriculumService.deleteCurriculumItem(curriculumId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/progress/grade-subject/{gradeSubjectId}")
    public ResponseEntity<ApiResponse<CurriculumProgressResponse>> getCurriculumProgress(
            @PathVariable Long gradeSubjectId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/curriculum/progress/grade-subject/{}", gradeSubjectId);
        ApiResponse<CurriculumProgressResponse> response = curriculumService.getCurriculumProgress(gradeSubjectId, academicYearId);
        return ResponseEntity.ok(response);
    }
}