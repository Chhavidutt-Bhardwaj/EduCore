package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.service.SectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/academic/sections")
@RequiredArgsConstructor
public class SectionController {
    
    private final SectionService sectionService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<SectionResponse>> createSection(@Valid @RequestBody CreateSectionRequest request) {
        log.info("POST /api/academic/sections - Section: {}", request.getSectionName());
        ApiResponse<SectionResponse> response = sectionService.createSection(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{sectionId}")
    public ResponseEntity<ApiResponse<SectionResponse>> getSectionById(@PathVariable Long sectionId) {
        log.info("GET /api/academic/sections/{}", sectionId);
        ApiResponse<SectionResponse> response = sectionService.getSectionById(sectionId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/grade/{gradeId}")
    public ResponseEntity<ApiResponse<List<SectionResponse>>> getSectionsByGrade(
            @PathVariable Long gradeId,
            @RequestParam Long academicYearId) {
        log.info("GET /api/academic/sections/grade/{}", gradeId);
        ApiResponse<List<SectionResponse>> response = sectionService.getSectionsByGrade(gradeId, academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<SectionResponse>>> getAllSections(@RequestParam Long academicYearId) {
        log.info("GET /api/academic/sections");
        ApiResponse<List<SectionResponse>> response = sectionService.getAllSections(academicYearId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{sectionId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<SectionResponse>> updateSection(
            @PathVariable Long sectionId,
            @Valid @RequestBody UpdateSectionRequest request) {
        log.info("PUT /api/academic/sections/{}", sectionId);
        ApiResponse<SectionResponse> response = sectionService.updateSection(sectionId, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{sectionId}/class-teacher")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> assignClassTeacher(
            @PathVariable Long sectionId,
            @RequestParam Long teacherId) {
        log.info("PUT /api/academic/sections/{}/class-teacher - Teacher: {}", sectionId, teacherId);
        ApiResponse<Void> response = sectionService.assignClassTeacher(sectionId, teacherId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{sectionId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSection(@PathVariable Long sectionId) {
        log.info("DELETE /api/academic/sections/{}", sectionId);
        ApiResponse<Void> response = sectionService.deleteSection(sectionId);
        return ResponseEntity.ok(response);
    }
}