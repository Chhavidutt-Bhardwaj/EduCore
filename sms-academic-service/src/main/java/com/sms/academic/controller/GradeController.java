package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.CreateGradeRequest;
import com.sms.academic.dto.response.GradeResponse;
import com.sms.academic.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/grades")
@RequiredArgsConstructor
public class GradeController {
    
    private final GradeService gradeService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GradeResponse>> createGrade(@Valid @RequestBody CreateGradeRequest request) {
        log.info("POST /api/academic/grades - Grade: {}", request.getGradeName());
        ApiResponse<GradeResponse> response = gradeService.createGrade(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{gradeId}")
    public ResponseEntity<ApiResponse<GradeResponse>> getGradeById(@PathVariable Long gradeId) {
        log.info("GET /api/academic/grades/{}", gradeId);
        ApiResponse<GradeResponse> response = gradeService.getGradeById(gradeId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<GradeResponse>>> getAllGrades() {
        log.info("GET /api/academic/grades");
        ApiResponse<List<GradeResponse>> response = gradeService.getAllGrades();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{gradeId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GradeResponse>> updateGrade(
            @PathVariable Long gradeId,
            @Valid @RequestBody CreateGradeRequest request) {
        log.info("PUT /api/academic/grades/{}", gradeId);
        ApiResponse<GradeResponse> response = gradeService.updateGrade(gradeId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{gradeId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteGrade(@PathVariable Long gradeId) {
        log.info("DELETE /api/academic/grades/{}", gradeId);
        ApiResponse<Void> response = gradeService.deleteGrade(gradeId);
        return ResponseEntity.ok(response);
    }
}