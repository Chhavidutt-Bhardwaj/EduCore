package com.sms.analytics.controller;

import com.sms.common.response.ApiResponse;
import com.sms.analytics.dto.response.*;
import com.sms.analytics.service.AIAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/ai/analytics")
@RequiredArgsConstructor
public class AIAnalyticsController {
    
    private final AIAnalyticsService aiAnalyticsService;
    
    @GetMapping("/students/{studentId}/performance-prediction")
    @PreAuthorize("hasAnyRole('STUDENT', 'PARENT', 'TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentPerformancePredictionResponse>> predictStudentPerformance(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/ai/analytics/students/{}/performance-prediction", studentId);
        ApiResponse<StudentPerformancePredictionResponse> response = 
            aiAnalyticsService.predictStudentPerformance(studentId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/sections/{sectionId}/at-risk-students")
    @PreAuthorize("hasAnyRole('TEACHER', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<StudentAtRiskResponse>>> identifyAtRiskStudents(
            @PathVariable Long sectionId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/ai/analytics/sections/{}/at-risk-students", sectionId);
        ApiResponse<List<StudentAtRiskResponse>> response = 
            aiAnalyticsService.identifyAtRiskStudents(sectionId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/students/{studentId}/dropout-risk")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<DropoutPredictionResponse>> predictDropoutRisk(
            @PathVariable Long studentId) {
        log.info("GET /api/ai/analytics/students/{}/dropout-risk", studentId);
        ApiResponse<DropoutPredictionResponse> response = 
            aiAnalyticsService.predictDropoutRisk(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/fee-collection/prediction")
    @PreAuthorize("hasAnyRole('ACCOUNTANT', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<FeeCollectionPredictionResponse>> predictFeeCollection(
            @RequestParam Long academicYearId,
            @RequestParam Integer month) {
        log.info("GET /api/ai/analytics/fee-collection/prediction");
        ApiResponse<FeeCollectionPredictionResponse> response = 
            aiAnalyticsService.predictFeeCollection(academicYearId, month);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/query")
    public ResponseEntity<ApiResponse<QueryResponse>> processNaturalLanguageQuery(
            @RequestParam String query,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        log.info("POST /api/ai/analytics/query - Query: {}", query);
        ApiResponse<QueryResponse> response = 
            aiAnalyticsService.processNaturalLanguageQuery(query, userId);
        return ResponseEntity.ok(response);
    }
}