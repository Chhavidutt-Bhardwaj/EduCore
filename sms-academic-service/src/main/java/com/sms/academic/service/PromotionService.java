package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.BulkPromoteRequest;
import com.sms.academic.dto.request.PromoteStudentRequest;
import com.sms.academic.dto.response.BulkPromotionResult;
import com.sms.academic.dto.response.PromotionEligibilityResponse;
import com.sms.academic.dto.response.PromotionResponse;

public interface PromotionService {

    /**
     * Promote or detain a single student.
     */
    ApiResponse<PromotionResponse> promoteStudent(PromoteStudentRequest request, Long promotedBy);

    /**
     * Bulk promote/detain all students in a section.
     * Returns per-student results.
     */
    ApiResponse<BulkPromotionResult> bulkPromoteSection(BulkPromoteRequest request, Long promotedBy);

    /**
     * Check which students in a section are eligible for promotion
     * based on exam results and attendance.
     */
    ApiResponse<PromotionEligibilityResponse> checkEligibility(
            Long sectionId, Long examId, Double minAttendancePct);
}