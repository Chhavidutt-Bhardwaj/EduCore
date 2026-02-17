package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface GradeService {
    ApiResponse<GradeResponse> createGrade(CreateGradeRequest request);
    ApiResponse<GradeResponse> getGradeById(Long gradeId);
    ApiResponse<List<GradeResponse>> getAllGrades();
    ApiResponse<GradeResponse> updateGrade(Long gradeId, CreateGradeRequest request);
    ApiResponse<Void> deleteGrade(Long gradeId);
}