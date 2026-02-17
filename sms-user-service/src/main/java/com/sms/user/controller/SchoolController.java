package com.sms.user.controller;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.SchoolOnboardingRequest;
import com.sms.user.dto.request.UpdateSchoolRequest;
import com.sms.user.dto.response.SchoolResponse;
import com.sms.user.service.SchoolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schools")
@RequiredArgsConstructor
public class SchoolController {
    
    private final SchoolService schoolService;
    
    @PostMapping("/onboard")
    public ResponseEntity<ApiResponse<SchoolResponse>> onboardSchool(
            @Valid @RequestBody SchoolOnboardingRequest request) {
        ApiResponse<SchoolResponse> response = schoolService.onboardSchool(request);
        return ResponseEntity.ok(response/*ApiResponse.success("School onboarded successfully", response)*/);
    }
    
    @GetMapping("/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolResponse>> getSchoolById(@PathVariable Long schoolId) {
        ApiResponse<SchoolResponse> response = schoolService.getSchoolById(schoolId);
        return ResponseEntity.ok(response/*ApiResponse.success("School retrieved successfully", response)*/);
    }
    
    @GetMapping("/subdomain/{subdomain}")
    public ResponseEntity<ApiResponse<SchoolResponse>> getSchoolBySubdomain(@PathVariable String subdomain) {
        ApiResponse<SchoolResponse> response = schoolService.getSchoolBySubdomain(subdomain);
        return ResponseEntity.ok(response/*ApiResponse.success("School retrieved successfully", response)*/);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<SchoolResponse>>> getAllSchools() {
        ApiResponse<List<SchoolResponse>> response = schoolService.getAllSchools();
        return ResponseEntity.ok(response/*ApiResponse.success("Schools retrieved successfully", response)*/);
    }
    
    @PutMapping("/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolResponse>> updateSchool(
            @PathVariable Long schoolId,
            @Valid @RequestBody UpdateSchoolRequest request) {
        ApiResponse<SchoolResponse> response = schoolService.updateSchool(schoolId, request);
        return ResponseEntity.ok(response/*ApiResponse.success("School updated successfully", response)*/);
    }
    
    @PutMapping("/{schoolId}/subscription")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateSubscription(
            @PathVariable Long schoolId,
            @RequestParam(required = false) String plan,
            @RequestParam(required = false) String status) {
        schoolService.updateSubscription(schoolId, plan, status);
        return ResponseEntity.ok(ApiResponse.success("Subscription updated successfully"));
    }
    
    @DeleteMapping("/{schoolId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSchool(@PathVariable Long schoolId) {
        schoolService.deleteSchool(schoolId);
        return ResponseEntity.ok(ApiResponse.success("School deleted successfully"));
    }
}