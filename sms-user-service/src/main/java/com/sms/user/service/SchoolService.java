package com.sms.user.service;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.SchoolOnboardingRequest;
import com.sms.user.dto.request.UpdateSchoolRequest;
import com.sms.user.dto.response.SchoolResponse;

import java.util.List;

public interface SchoolService {
    ApiResponse<SchoolResponse> onboardSchool(SchoolOnboardingRequest request);
    ApiResponse<SchoolResponse> getSchoolById(Long schoolId);
    ApiResponse<SchoolResponse> getSchoolBySubdomain(String subdomain);
    ApiResponse<List<SchoolResponse>> getAllSchools();
    ApiResponse<SchoolResponse> updateSchool(Long schoolId, UpdateSchoolRequest request);
    ApiResponse<Void> updateSubscription(Long schoolId, String plan, String status);
    ApiResponse<Void> deleteSchool(Long schoolId);
}