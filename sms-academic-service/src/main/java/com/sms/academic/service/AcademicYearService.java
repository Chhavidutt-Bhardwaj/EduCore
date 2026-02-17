package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface AcademicYearService {
    ApiResponse<AcademicYearResponse> createAcademicYear(CreateAcademicYearRequest request);
    ApiResponse<AcademicYearResponse> getAcademicYearById(Long academicYearId);
    ApiResponse<AcademicYearResponse> getCurrentAcademicYear();
    ApiResponse<List<AcademicYearResponse>> getAllAcademicYears();
    ApiResponse<AcademicYearResponse> updateAcademicYear(Long academicYearId, CreateAcademicYearRequest request);
    ApiResponse<Void> setCurrentAcademicYear(Long academicYearId);
    ApiResponse<Void> deleteAcademicYear(Long academicYearId);
    
    // Term Management
    ApiResponse<TermResponse> createTerm(CreateTermRequest request);
    ApiResponse<List<TermResponse>> getTermsByAcademicYear(Long academicYearId);
    ApiResponse<TermResponse> getCurrentTerm();
    ApiResponse<Void> setCurrentTerm(Long termId);
}