package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.AcademicYearService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/years")
@RequiredArgsConstructor
public class AcademicYearController {
    
    private final AcademicYearService academicYearService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> createAcademicYear(
            @Valid @RequestBody CreateAcademicYearRequest request) {
        log.info("POST /api/academic/years - Year: {}", request.getYearName());
        ApiResponse<AcademicYearResponse> response = academicYearService.createAcademicYear(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{yearId}")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> getAcademicYearById(@PathVariable Long yearId) {
        log.info("GET /api/academic/years/{}", yearId);
        ApiResponse<AcademicYearResponse> response = academicYearService.getAcademicYearById(yearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> getCurrentAcademicYear() {
        log.info("GET /api/academic/years/current");
        ApiResponse<AcademicYearResponse> response = academicYearService.getCurrentAcademicYear();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<AcademicYearResponse>>> getAllAcademicYears() {
        log.info("GET /api/academic/years");
        ApiResponse<List<AcademicYearResponse>> response = academicYearService.getAllAcademicYears();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{yearId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> updateAcademicYear(
            @PathVariable Long yearId,
            @Valid @RequestBody CreateAcademicYearRequest request) {
        log.info("PUT /api/academic/years/{}", yearId);
        ApiResponse<AcademicYearResponse> response = academicYearService.updateAcademicYear(yearId, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{yearId}/set-current")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> setCurrentAcademicYear(@PathVariable Long yearId) {
        log.info("PUT /api/academic/years/{}/set-current", yearId);
        ApiResponse<Void> response = academicYearService.setCurrentAcademicYear(yearId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{yearId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAcademicYear(@PathVariable Long yearId) {
        log.info("DELETE /api/academic/years/{}", yearId);
        ApiResponse<Void> response = academicYearService.deleteAcademicYear(yearId);
        return ResponseEntity.ok(response);
    }
    
    // Term Management
    @PostMapping("/terms")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<TermResponse>> createTerm(@Valid @RequestBody CreateTermRequest request) {
        log.info("POST /api/academic/years/terms - Term: {}", request.getTermName());
        ApiResponse<TermResponse> response = academicYearService.createTerm(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{yearId}/terms")
    public ResponseEntity<ApiResponse<List<TermResponse>>> getTermsByAcademicYear(@PathVariable Long yearId) {
        log.info("GET /api/academic/years/{}/terms", yearId);
        ApiResponse<List<TermResponse>> response = academicYearService.getTermsByAcademicYear(yearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/terms/current")
    public ResponseEntity<ApiResponse<TermResponse>> getCurrentTerm() {
        log.info("GET /api/academic/years/terms/current");
        ApiResponse<TermResponse> response = academicYearService.getCurrentTerm();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/terms/{termId}/set-current")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> setCurrentTerm(@PathVariable Long termId) {
        log.info("PUT /api/academic/years/terms/{}/set-current", termId);
        ApiResponse<Void> response = academicYearService.setCurrentTerm(termId);
        return ResponseEntity.ok(response);
    }
}