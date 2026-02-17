package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface SubjectService {
    ApiResponse<SubjectResponse> createSubject(CreateSubjectRequest request);
    ApiResponse<SubjectResponse> getSubjectById(Long subjectId);
    ApiResponse<List<SubjectResponse>> getAllSubjects();
    ApiResponse<SubjectResponse> updateSubject(Long subjectId, CreateSubjectRequest request);
    ApiResponse<Void> deleteSubject(Long subjectId);
    
    // Grade-Subject Mapping
    ApiResponse<GradeSubjectResponse> assignSubjectToGrade(AssignSubjectToGradeRequest request);
    ApiResponse<List<GradeSubjectResponse>> getGradeSubjects(Long gradeId, Long academicYearId);
    ApiResponse<Void> removeSubjectFromGrade(Long gradeSubjectId);
    
    // Section-Subject-Teacher Assignment
    ApiResponse<SectionSubjectResponse> assignSubjectToSection(AssignSubjectToSectionRequest request);
    ApiResponse<List<SectionSubjectResponse>> getSectionSubjects(Long sectionId);
    ApiResponse<Void> updateSectionSubjectTeacher(Long sectionSubjectId, Long teacherId);
    ApiResponse<List<SectionSubjectResponse>> getTeacherSubjects(Long teacherId);
}