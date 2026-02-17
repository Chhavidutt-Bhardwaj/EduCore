package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface GradingService {
    ApiResponse<GradingScaleResponse> createGradingScale(CreateGradingScaleRequest request);
    ApiResponse<List<GradingScaleResponse>> getAllGradingScales();
    ApiResponse<GradingScaleResponse> getGradingScaleById(Long scaleId);
    ApiResponse<GradingScaleResponse> updateGradingScale(Long scaleId, CreateGradingScaleRequest request);
    ApiResponse<Void> setDefaultGradingScale(Long scaleId);
    ApiResponse<Void> deleteGradingScale(Long scaleId);
}