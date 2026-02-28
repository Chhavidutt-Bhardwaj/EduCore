package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface CurriculumService {
    ApiResponse<CurriculumResponse> createCurriculumItem(CreateCurriculumRequest request);
    ApiResponse<List<CurriculumResponse>> getGradeSubjectCurriculum(Long gradeSubjectId, Long academicYearId);
    ApiResponse<List<CurriculumResponse>> getSectionCurriculum(Long sectionId, Long subjectId, Long academicYearId);
    ApiResponse<CurriculumResponse> updateCurriculumItem(Long curriculumId, UpdateCurriculumRequest request);
    ApiResponse<Void> markCurriculumComplete(Long curriculumId);
    ApiResponse<Void> deleteCurriculumItem(Long curriculumId);
    ApiResponse<CurriculumProgressResponse> getCurriculumProgress(Long sectionId, Long subjectId);
}