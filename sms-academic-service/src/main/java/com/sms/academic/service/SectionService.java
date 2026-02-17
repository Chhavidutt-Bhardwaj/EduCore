package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface SectionService {
    ApiResponse<SectionResponse> createSection(CreateSectionRequest request);
    ApiResponse<SectionResponse> getSectionById(Long sectionId);
    ApiResponse<List<SectionResponse>> getSectionsByGrade(Long gradeId, Long academicYearId);
    ApiResponse<List<SectionResponse>> getAllSections(Long academicYearId);
    ApiResponse<SectionResponse> updateSection(Long sectionId, UpdateSectionRequest request);
    ApiResponse<Void> deleteSection(Long sectionId);
    ApiResponse<Void> assignClassTeacher(Long sectionId, Long teacherId);
}