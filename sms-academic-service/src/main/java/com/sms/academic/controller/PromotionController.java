package com.sms.academic.controller;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.BulkPromoteRequest;
import com.sms.academic.dto.request.PromoteStudentRequest;
import com.sms.academic.dto.response.BulkPromotionResult;
import com.sms.academic.dto.response.PromotionEligibilityResponse;
import com.sms.academic.dto.response.PromotionResponse;
import com.sms.academic.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/academic/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    /**
     * Promote or detain a single student.
     * Only SCHOOL_ADMIN and PRINCIPAL can perform promotions.
     */
    @PostMapping("/student")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<PromotionResponse>> promoteStudent(
            @Valid @RequestBody PromoteStudentRequest request,
            @RequestAttribute("userId") Long promotedBy) {
        log.info("POST /api/academic/promotions/student - studentId: {}", request.getStudentId());
        ApiResponse<PromotionResponse> response = promotionService.promoteStudent(request, promotedBy);
        return ResponseEntity.ok(response);
    }

    /**
     * Bulk promote/detain all students in a section.
     */
    @PostMapping("/section/bulk")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<BulkPromotionResult>> bulkPromoteSection(
            @Valid @RequestBody BulkPromoteRequest request,
            @RequestAttribute("userId") Long promotedBy) {
        log.info("POST /api/academic/promotions/section/bulk - sectionId: {}", request.getFromSectionId());
        ApiResponse<BulkPromotionResult> response = promotionService.bulkPromoteSection(request, promotedBy);
        return ResponseEntity.ok(response);
    }

    /**
     * Check promotion eligibility for all students in a section.
     * Returns per-student eligibility with reasons for ineligibility.
     */
    @GetMapping("/eligibility/section/{sectionId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER')")
    public ResponseEntity<ApiResponse<PromotionEligibilityResponse>> checkEligibility(
            @PathVariable Long sectionId,
            @RequestParam Long examId,
            @RequestParam(required = false, defaultValue = "75.0") Double minAttendancePct) {
        log.info("GET /api/academic/promotions/eligibility/section/{} - examId: {}", sectionId, examId);
        ApiResponse<PromotionEligibilityResponse> response =
                promotionService.checkEligibility(sectionId, examId, minAttendancePct);
        return ResponseEntity.ok(response);
    }
}