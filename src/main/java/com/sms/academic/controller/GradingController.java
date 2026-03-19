package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.CreateGradingScaleRequest;
import com.sms.academic.dto.response.GradingScaleResponse;
import com.sms.academic.service.GradingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/grading-scales")
@RequiredArgsConstructor
public class GradingController {
    
    private final GradingService gradingService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GradingScaleResponse>> createGradingScale(
            @Valid @RequestBody CreateGradingScaleRequest request) {
        log.info("POST /api/academic/grading-scales");
        ApiResponse<GradingScaleResponse> response = gradingService.createGradingScale(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<GradingScaleResponse>>> getAllGradingScales() {
        log.info("GET /api/academic/grading-scales");
        ApiResponse<List<GradingScaleResponse>> response = gradingService.getAllGradingScales();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{scaleId}")
    public ResponseEntity<ApiResponse<GradingScaleResponse>> getGradingScaleById(@PathVariable Long scaleId) {
        log.info("GET /api/academic/grading-scales/{}", scaleId);
        ApiResponse<GradingScaleResponse> response = gradingService.getGradingScaleById(scaleId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{scaleId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GradingScaleResponse>> updateGradingScale(
            @PathVariable Long scaleId,
            @Valid @RequestBody CreateGradingScaleRequest request) {
        log.info("PUT /api/academic/grading-scales/{}", scaleId);
        ApiResponse<GradingScaleResponse> response = gradingService.updateGradingScale(scaleId, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{scaleId}/set-default")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> setDefaultGradingScale(@PathVariable Long scaleId) {
        log.info("PUT /api/academic/grading-scales/{}/set-default", scaleId);
        ApiResponse<Void> response = gradingService.setDefaultGradingScale(scaleId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{scaleId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteGradingScale(@PathVariable Long scaleId) {
        log.info("DELETE /api/academic/grading-scales/{}", scaleId);
        ApiResponse<Void> response = gradingService.deleteGradingScale(scaleId);
        return ResponseEntity.ok(response);
    }
}