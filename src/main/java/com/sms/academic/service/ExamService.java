package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface ExamService {
    // Exam Type Management
    ApiResponse<ExamTypeResponse> createExamType(CreateExamTypeRequest request);
    ApiResponse<List<ExamTypeResponse>> getAllExamTypes();
    
    // Exam Management
    ApiResponse<ExamResponse> createExam(CreateExamRequest request);
    ApiResponse<ExamResponse> getExamById(Long examId);
    ApiResponse<List<ExamResponse>> getAllExams(Long academicYearId);
    ApiResponse<ExamResponse> updateExam(Long examId, UpdateExamRequest request);
    ApiResponse<Void> deleteExam(Long examId);
    
    // Exam Schedule
    ApiResponse<ExamScheduleResponse> createExamSchedule(CreateExamScheduleRequest request);
    ApiResponse<List<ExamScheduleResponse>> getExamSchedules(Long examId);
    ApiResponse<ExamScheduleResponse> updateExamSchedule(Long scheduleId, UpdateExamScheduleRequest request);
    ApiResponse<List<ExamScheduleResponse>> getSectionExamSchedule(Long sectionId, Long examId);
    
    // Marks Entry
    ApiResponse<StudentExamMarkResponse> enterStudentMarks(EnterStudentMarksRequest request);
    ApiResponse<List<StudentExamMarkResponse>> enterBulkMarks(List<EnterStudentMarksRequest> requests);
    ApiResponse<List<StudentExamMarkResponse>> getExamScheduleMarks(Long examScheduleId);
    ApiResponse<StudentExamMarkResponse> updateStudentMarks(Long markId, EnterStudentMarksRequest request);
    
    // Results & Reports
    ApiResponse<Void> publishExamResults(Long examId);
    ApiResponse<StudentReportCardResponse> generateReportCard(Long studentId, Long examId);
    ApiResponse<List<StudentReportCardResponse>> generateClassReportCards(Long sectionId, Long examId);
    ApiResponse<ExamAnalyticsResponse> getExamAnalytics(Long examId);
    ApiResponse<SubjectAnalyticsResponse> getSubjectAnalytics(Long examScheduleId);
}